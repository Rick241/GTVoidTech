package ricky.ceu.gtvoidtech.common.metatileentities.machines;

import java.util.List;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;

import org.jetbrains.annotations.NotNull;

import gregtech.api.gui.widgets.ClickButtonWidget;
import gregtech.api.gui.Widget;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.metatileentity.multiblock.RecipeMapMultiblockController;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.recipes.Recipe;
import gregtech.api.unification.material.Materials;
import gregtech.client.renderer.texture.cube.OrientedOverlayRenderer;
import gregtech.client.renderer.texture.cube.SimpleOverlayRenderer;

import gregicality.multiblocks.api.capability.impl.GCYMMultiblockRecipeLogic;
import gregicality.multiblocks.api.metatileentity.GCYMRecipeMapMultiblockController;
import gregicality.multiblocks.api.unification.GCYMMaterials;
import gregicality.multiblocks.common.block.GCYMMetaBlocks;
import gregicality.multiblocks.common.block.blocks.BlockUniqueCasing;

import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.api.recipes.properties.HIF_PressureProperty;
import ricky.ceu.gtvoidtech.api.render.VTTextures;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockUniqueCasings;

/**
 * Hot Isostatic Furnace.
 * <ul>
 *   <li>GUI «Pressurize» — тратит Argon из IMPORT_FLUIDS, поднимает pressure и purity</li>
 *   <li>Рецепт только при purity == 100% и pressure ≥ требования рецепта</li>
 *   <li>После цикла purity падает (через HIFRecipeLogic.completeRecipe)</li>
 * </ul>
 */
public class VTHotIsostaticFurnace extends GCYMRecipeMapMultiblockController {

    public static final int MAX_PRESSURE = 1000;
    public static final int MAX_PURITY = 100;
    public static final int ARGON_PER_PRESSURIZE = 1000;
    public static final int PRESSURE_PER_PRESSURIZE = 50;
    public static final int PURITY_PER_PRESSURIZE = 10;
    public static final int PURITY_LOSS_AFTER_RECIPE = 25;
    public static final int PURITY_LOSS_WITH_FILTER = 5;

    private int pressure;
    private int purity;

    public VTHotIsostaticFurnace(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId, VTRecipeMaps.HOT_ISOSTATIC_FURNACE);
        // GCYM ставит GCYMMultiblockRecipeLogic в super — подменяем своей
        this.recipeMapWorkable = new HIFRecipeLogic(this);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new VTHotIsostaticFurnace(metaTileEntityId);
    }

    @Override
    public boolean isParallel() {
        return false;
    }

    @Override
    public boolean isTiered() {
        return true;
    }

    // ======================== Pressure / Purity ========================

    public int getPressure() {
        return pressure;
    }

    public int getPurity() {
        return purity;
    }

    public void onRecipeCompleted() {
        boolean hasFilter = false; // optional UHV filter hatch — подключить позже
        purity = Math.max(0, purity - (hasFilter ? PURITY_LOSS_WITH_FILTER : PURITY_LOSS_AFTER_RECIPE));
        markDirty();
    }

    /** Кнопка GUI: 1000 mB Ar → +pressure, +purity */
    public void tryPressurize() {
        if (getWorld() == null || getWorld().isRemote) return;
        if (!isStructureFormed()) return;

        if (!drainArgon(ARGON_PER_PRESSURIZE, true)) return;
        drainArgon(ARGON_PER_PRESSURIZE, false);

        pressure = Math.min(MAX_PRESSURE, pressure + PRESSURE_PER_PRESSURIZE);
        purity = Math.min(MAX_PURITY, purity + PURITY_PER_PRESSURIZE);
        markDirty();
    }

    /**
     * Слив аргона из IMPORT_FLUIDS (IFluidTank).
     * Сначала simulate=true, потом false.
     */
    private boolean drainArgon(int amount, boolean simulate) {
        int needed = amount;
        for (IFluidTank tank : getAbilities(MultiblockAbility.IMPORT_FLUIDS)) {
            FluidStack content = tank.getFluid();
            if (content == null || content.amount <= 0) continue;
            if (content.getFluid() != Materials.Argon.getFluid()) continue;

            int canTake = Math.min(needed, content.amount);
            FluidStack drained = tank.drain(canTake, !simulate);
            if (drained != null && drained.amount > 0) {
                needed -= drained.amount;
                if (needed <= 0) return true;
            }
        }
        return needed <= 0;
    }

    /**
     * Доп. проверки перед стартом рецепта (вызывается из MultiblockRecipeLogic).
     */
    @Override
    public boolean checkRecipe(@NotNull Recipe recipe, boolean consumeIfSuccess) {
        if (purity < MAX_PURITY) {
            return false;
        }
        if (recipe.hasProperty(HIF_PressureProperty.getInstance())) {
            int required = recipe.getProperty(HIF_PressureProperty.getInstance(), 0);
            if (pressure < required) {
                return false;
            }
        }
        return super.checkRecipe(recipe, consumeIfSuccess);
    }

    // ======================== Recipe Logic ========================

    /**
     * completeRecipe() есть только у AbstractRecipeLogic / MultiblockRecipeLogic,
     * не у контроллера — поэтому override здесь.
     */
    private static class HIFRecipeLogic extends GCYMMultiblockRecipeLogic {

        public HIFRecipeLogic(RecipeMapMultiblockController tile) {
            super(tile);
        }

        @Override
        protected void completeRecipe() {
            super.completeRecipe();
            if (metaTileEntity instanceof VTHotIsostaticFurnace) {
                ((VTHotIsostaticFurnace) metaTileEntity).onRecipeCompleted();
            }
        }
    }

    // ======================== GUI ========================
    // Multiblock UI: 198x208, display 4,4..117, player inv y=125, side buttons x=173.
    // Pressure/Purity — только в addDisplayText (без второго AdvancedTextWidget).
    // Pressurize — flex-кнопка справа (173,125), не над инвентарём.

    @Override
    protected Widget getFlexButton(int x, int y, int width, int height) {
        return new ClickButtonWidget(x, y, width, height,
                I18n.format("gtvoidtech.gui.hif.pressurize"),
                clickData -> tryPressurize())
                .setTooltipText("gtvoidtech.gui.hif.pressurize.tooltip");
    }

    @Override
    protected void addDisplayText(List<ITextComponent> textList) {
        super.addDisplayText(textList);
        if (isStructureFormed()) {
            textList.add(new TextComponentString(
                    TextFormatting.GRAY + "Pressure: " + TextFormatting.AQUA + pressure + "/" + MAX_PRESSURE));
            TextFormatting color = purity >= MAX_PURITY ? TextFormatting.GREEN : TextFormatting.RED;
            textList.add(new TextComponentString(
                    TextFormatting.GRAY + "Purity: " + color + purity + "%"));
        }
    }

    // ======================== Structure (как в репозитории) ========================

    @Override
    protected @NotNull BlockPattern createStructurePattern() {
        return FactoryBlockPattern.start()
                .aisle(" CCCCC ", " CPEDC ", " CQMQC ", " CQQQC ", " CQQQC ", "  CCC  ", "       ", "       ",
                        "       ", "       ")
                .aisle("CQQQQQC", "CHHHHHC", "CKKKKKC", "CKKKKKC", "CHHHHHC", " CQQQC ", "   F   ", "   F   ",
                        "   F   ", "   C   ")
                .aisle("CQQQQQC", "QHHHHHQ", "QKAAAKQ", "QKAAAKQ", "QHHHHHQ", "CQQQQQC", "       ", "       ",
                        "       ", "   C   ")
                .aisle("CQQQQQC", "QHHHHHQ", "IKAAAKO", "QKAAAKQ", "QHHJHHQ", "CQQJQQC", " F Y F ", " F J F ",
                        " F J F ", " CCLCC ")
                .aisle("CQQQQQC", "QHHHHHQ", "QKAAAKQ", "QKAAAKQ", "QHHHHHQ", "CQQQQQC", "       ", "       ",
                        "       ", "   C   ")
                .aisle("CQQQQQC", "CHHHHHC", "CKKKKKC", "CKKKKKC", "CHHHHHC", " CQQQC ", "   F   ", "   F   ",
                        "   F   ", "   C   ")
                .aisle(" CCCCC ", " CQQQC ", " CQSQC ", " CQQQC ", " CQQQC ", "  CCC  ", "       ", "       ",
                        "       ", "       ")
                .where(' ', any())
                .where('C', states(getCasingState1()))
                .where('Q', states(getCasingState2()))
                .where('H', states(getCasingState3()))
                .where('E', abilities(MultiblockAbility.INPUT_ENERGY))
                .where('I', abilities(MultiblockAbility.IMPORT_ITEMS))
                .where('O', abilities(MultiblockAbility.EXPORT_ITEMS))
                .where('L', abilities(MultiblockAbility.MUFFLER_HATCH))
                .where('P', abilities(MultiblockAbility.IMPORT_FLUIDS))
                .where('D', abilities(MultiblockAbility.EXPORT_FLUIDS))
                .where('M', abilities(MultiblockAbility.MAINTENANCE_HATCH))
                .where('F', frames(GCYMMaterials.MaragingSteel300))
                .where('Y', states(getCasingState4()))
                .where('J', states(getCasingState5()))
                .where('S', selfPredicate())
                .where('K', states(getCasingState6()))
                .where('A', air())
                .build();
    }

    private static IBlockState getCasingState1() {
        return VTMetaBlocks.LARGE_MULTIBLOCK_CASING
                .getState(VTBlockLargeMultiblockCasing.CasingType.MARAGING_STEEL);
    }

    private static IBlockState getCasingState2() {
        return VTMetaBlocks.LARGE_MULTIBLOCK_CASING
                .getState(VTBlockLargeMultiblockCasing.CasingType.ALUMINA_ISOLATING_CASING);
    }

    private static IBlockState getCasingState3() {
        return VTMetaBlocks.LARGE_MULTIBLOCK_CASING
                .getState(VTBlockLargeMultiblockCasing.CasingType.HSLA_STEEL_CASING);
    }

    private static IBlockState getCasingState4() {
        return VTMetaBlocks.UNIQUE_CASINGS.getState(VTBlockUniqueCasings.CasingType.HYDRAULIC_PRESS);
    }

    private static IBlockState getCasingState5() {
        return VTMetaBlocks.UNIQUE_CASINGS.getState(VTBlockUniqueCasings.CasingType.PRESS_PIPE);
    }

    private static IBlockState getCasingState6() {
        return GCYMMetaBlocks.UNIQUE_CASING
                .getState(BlockUniqueCasing.UniqueCasingType.MOLYBDENUM_DISILICIDE_COIL);
    }

    @Override
    public SimpleOverlayRenderer getBaseTexture(IMultiblockPart iMultiblockPart) {
        return VTTextures.HOT_ISOSTATIC_FURNACE_CASING;
    }

    @Override
    protected @NotNull OrientedOverlayRenderer getFrontOverlay() {
        return VTTextures.HOT_ISOSTATIC_FURNACE_OVERLAY;
    }

    // ======================== NBT ========================

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);
        data.setInteger("HIFPressure", pressure);
        data.setInteger("HIFPurity", purity);
        return data;
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        this.pressure = data.getInteger("HIFPressure");
        this.purity = data.getInteger("HIFPurity");
    }
}
