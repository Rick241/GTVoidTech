package ricky.ceu.gtvoidtech.common.metatileentities.machines;

import static gregtech.api.util.RelativeDirection.*;

import java.util.List;

import gregtech.common.blocks.BlockMetalCasing;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.items.ItemStackHandler;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.GTValues;
import gregtech.api.capability.impl.MultiblockRecipeLogic;
import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.ModularUI;
import gregtech.api.gui.widgets.SlotWidget;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.metatileentity.multiblock.RecipeMapMultiblockController;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.pattern.TraceabilityPredicate;
import gregtech.api.recipes.Recipe;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;
import gregtech.common.blocks.BlockGlassCasing;
import gregtech.common.blocks.BlockMultiblockCasing;
import gregtech.common.blocks.MetaBlocks;
import gregtech.common.metatileentities.MetaTileEntities;

import ricky.ceu.gtvoidtech.api.metatileentity.multiblock.VTMultiblockAbility;
import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.api.util.CircuitImprintHelper;
import ricky.ceu.gtvoidtech.api.util.GTVoidTechTraceabilityPredicate;
import ricky.ceu.gtvoidtech.common.item.VTMetaItems;

public class VTCircuitAssemblyLine extends RecipeMapMultiblockController {

    private final ItemStackHandler imprintSlot = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return VTMetaItems.CIRCUIT_IMPRINT.isItemEqual(stack)
                    && !CircuitImprintHelper.getImprintedCircuit(stack).isEmpty();
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            super.onContentsChanged(slot);
            markDirty();
        }
    };

    public VTCircuitAssemblyLine(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId, VTRecipeMaps.CIRCUIT_ASSEMBLY_LINE_RECIPES);
        this.recipeMapWorkable = new CircuitAssemblyLineLogic(this);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new VTCircuitAssemblyLine(metaTileEntityId);
    }

    public @NotNull ItemStack getImprintStack() {
        return imprintSlot.getStackInSlot(0);
    }

    @Override
    protected @NotNull BlockPattern createStructurePattern() {
        TraceabilityPredicate qubitAbility = abilities(VTMultiblockAbility.INPUT_QUBIT).setMaxGlobalLimited(2);
        TraceabilityPredicate computationAbility = abilities(MultiblockAbility.COMPUTATION_DATA_RECEPTION).setMaxGlobalLimited(1);

        // Обшивка C: Solid Steel Casing + Maintenance + до 3 Fluid Input Hatch + Qubit Input + Computation Data Hatch
        TraceabilityPredicate steelCasingPredicate = states(getSteelCasingState())
                .or(autoAbilities(false, true, false, false, true, false, false))
                .or(abilities(MultiblockAbility.IMPORT_FLUIDS).setMaxGlobalLimited(3))
                .or(qubitAbility)
                .or(computationAbility);

        // Крыша Y: Solid Steel Casing + до 2 Energy Hatch
        TraceabilityPredicate roofCasingPredicate = states(getSteelCasingState())
                .or(abilities(MultiblockAbility.INPUT_ENERGY)
                        .setMinGlobalLimited(1)
                        .setMaxGlobalLimited(2));

        // I: Component Casings (Motor Casings или Robot Arm Casings)
        TraceabilityPredicate componentCasingPredicate = GTVoidTechTraceabilityPredicate.motorCasings()
                .or(GTVoidTechTraceabilityPredicate.robotArmCasings());

        return FactoryBlockPattern.start(RIGHT, DOWN, FRONT)
                // Срез 1: Передний торец (строки идут СВЕРХУ ВНИЗ: от крыши до пола!)
                .aisle(
                        " YYY ",
                        "CCCCC",
                        "CFFFC",
                        "CFFFC",
                        "CCSCC",
                        "CCCCC"
                )
                // Срезы 2..17: Рабочие сегменты (от 4 в базовой версии длиной 6 до 16 в максимальной длиной 18)
                .aisle(
                        "YYYYY",
                        "C C C",
                        "F   F",
                        "F I F",
                        "GQXQG",
                        "PXXXC"
                ).setRepeatable(4, 16)
                // Срез 18: Задний торец (с выходной шиной O)
                .aisle(
                        " YYY ",
                        "CCCCC",
                        "CCCCC",
                        "CCCCC",
                        "CCOCC",
                        "CCCCC"
                )
                .where('S', selfPredicate())
                .where('C', steelCasingPredicate)
                .where('Y', roofCasingPredicate)
                .where('X', states(MetaBlocks.MULTIBLOCK_CASING
                        .getState(BlockMultiblockCasing.MultiblockCasingType.ASSEMBLY_CONTROL)))
                .where('Q', states(MetaBlocks.MULTIBLOCK_CASING
                        .getState(BlockMultiblockCasing.MultiblockCasingType.ASSEMBLY_LINE_CASING)))
                .where('G', states(MetaBlocks.MULTIBLOCK_CASING
                        .getState(BlockMultiblockCasing.MultiblockCasingType.GRATE_CASING)))
                .where('F', states(MetaBlocks.TRANSPARENT_CASING
                        .getState(BlockGlassCasing.CasingType.LAMINATED_GLASS)))
                .where('P', metaTileEntities(MetaTileEntities.ITEM_IMPORT_BUS[GTValues.ULV]))
                .where('O', metaTileEntities(MetaTileEntities.ITEM_EXPORT_BUS[GTValues.ULV]))
                .where('I', componentCasingPredicate)
                .where(' ', any())
                .build();
    }

    protected static IBlockState getSteelCasingState() {
        return MetaBlocks.METAL_CASING.getState(BlockMetalCasing.MetalCasingType.STEEL_SOLID);
    }


    @SideOnly(Side.CLIENT)
    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart sourcePart) {
        return Textures.SOLID_STEEL_CASING;
    }

    @SideOnly(Side.CLIENT)
    @Override
    protected @NotNull ICubeRenderer getFrontOverlay() {
        return Textures.ASSEMBLER_OVERLAY;
    }

    @Override
    protected ModularUI.Builder createUITemplate(EntityPlayer entityPlayer) {
        ModularUI.Builder builder = super.createUITemplate(entityPlayer);
        // Добавляем слот для Circuit Imprint справа внизу (рядом с дисплеем контроллера)
        builder.widget(new SlotWidget(imprintSlot, 0, 152, 104, true, true)
                .setBackgroundTexture(GuiTextures.SLOT, GuiTextures.CIRCUIT_OVERLAY)
                .setTooltipText("gtvoidtech.machine.circuit_assembly_line.imprint_slot"));
        return builder;
    }

    @Override
    protected void addDisplayText(List<ITextComponent> textList) {
        super.addDisplayText(textList);
        if (isStructureFormed()) {
            ItemStack imprinted = CircuitImprintHelper.getImprintedCircuit(getImprintStack());
            if (!imprinted.isEmpty()) {
                textList.add(new TextComponentTranslation("gtvoidtech.machine.circuit_assembly_line.target",
                        imprinted.getDisplayName())
                        .setStyle(new Style().setColor(TextFormatting.AQUA)));
            } else {
                textList.add(new TextComponentTranslation("gtvoidtech.machine.circuit_assembly_line.no_imprint")
                        .setStyle(new Style().setColor(TextFormatting.RED)));
            }
        }
    }

    @Override
    public void onRemoval() {
        super.onRemoval();
        if (!getWorld().isRemote) {
            ItemStack stack = imprintSlot.getStackInSlot(0);
            if (!stack.isEmpty()) {
                net.minecraft.inventory.InventoryHelper.spawnItemStack(getWorld(),
                        getPos().getX(), getPos().getY(), getPos().getZ(), stack);
            }
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);
        data.setTag("ImprintSlot", imprintSlot.serializeNBT());
        return data;
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        if (data.hasKey("ImprintSlot")) {
            imprintSlot.deserializeNBT(data.getCompoundTag("ImprintSlot"));
        }
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, @NotNull List<String> tooltip, boolean advanced) {
        super.addInformation(stack, world, tooltip, advanced);
        tooltip.add(I18n.format("gtvoidtech.machine.circuit_assembly_line.tooltip.1"));
        tooltip.add(I18n.format("gtvoidtech.machine.circuit_assembly_line.tooltip.2"));
    }

    private static class CircuitAssemblyLineLogic extends MultiblockRecipeLogic {

        private final VTCircuitAssemblyLine controller;

        public CircuitAssemblyLineLogic(VTCircuitAssemblyLine controller) {
            super(controller, true);
            this.controller = controller;
        }

        @Override
        public boolean checkRecipe(@NotNull Recipe recipe) {
            ItemStack imprint = controller.getImprintStack();
            if (imprint.isEmpty() || recipe.getOutputs().isEmpty()) {
                return false;
            }
            // Проверяем, что выходной предмет рецепта совпадает с отпечатком в контроллере
            if (!CircuitImprintHelper.matchesCircuit(imprint, recipe.getOutputs().get(0))) {
                return false;
            }
            return super.checkRecipe(recipe);
        }
    }
}
