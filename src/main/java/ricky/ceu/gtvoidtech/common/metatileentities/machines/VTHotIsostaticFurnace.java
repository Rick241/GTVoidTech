package ricky.ceu.gtvoidtech.common.metatileentities.machines;

import java.util.List;

import gregtech.api.block.IHeatingCoilBlockStats;
import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.ModularUI;
import gregtech.api.gui.widgets.ToggleButtonWidget;
import gregtech.api.pattern.PatternMatchContext;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;

import org.jetbrains.annotations.NotNull;

import gregtech.api.gui.Widget;
import gregtech.api.gui.widgets.ClickButtonWidget;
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

import ricky.ceu.gtvoidtech.api.metatileentity.VTMultiblockController;
import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.api.recipes.properties.HIF_PressureProperty;
import ricky.ceu.gtvoidtech.api.recipes.properties.HIF_QualityProperty;
import ricky.ceu.gtvoidtech.api.recipes.properties.HIF_TemperatureProperty;
import ricky.ceu.gtvoidtech.api.render.VTTextures;
import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.api.util.GTVoidTechTraceabilityPredicate;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockUniqueCasings;

/**
 * Hot Isostatic Furnace.
 * <ul>
 * <li>GUI «Pressurize» — тратит Argon из IMPORT_FLUIDS, поднимает pressure и purity</li>
 * <li>Рецепт только при purity == 100% и pressure ≥ требования рецепта</li>
 * <li>После цикла purity падает (через HIFRecipeLogic.completeRecipe)</li>
 * </ul>
 */
public class VTHotIsostaticFurnace extends VTMultiblockController {

    public static final int MAX_PRESSURE = 1000;
    public static final int MAX_PURITY = 100;
    public static final int ARGON_PER_SECOND = 1000;
    public static final int PURITY_PER_FULL_PRESSURE = 20;
    public static final int PURITY_LOSS_AFTER_RECIPE = 1;
    public static final int PURITY_LOSS_WITH_FILTER = 1;
    public static final int PURITY_DECAY_INTERVAL = 100;
    public static final int DUMP_PER_SECOND = 1000;
    public static final int PRESSURE_MULTIPLIER = 2; // buffer at 100% = hatchCapacity * 2


    private int pressure;
    private int purity;
    private boolean pressurizingMode = false;
    private boolean purityGrantedThisCycle = false;
    private boolean wasFullyDumped = false;
    private int pressurizeTimer = 0;
    private int argonBuffer = 0;
    private int purityDecayTimer = 0;
    private int dumpTimer = 0;
    private int coilTemperature = 0;



    public static final int PRESSURIZE_INTERVAL = 5; // ticks
    public static final long ENERGY_PER_PRESSURIZE = 512; // EU per cycle

    public static final int FILTER_REGEN_INTERVAL = 100; // раз в 5 секунд (100 тиков) фильтр поднимает чистоту на +1%
    private int filterRegenTimer = 0;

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


    public boolean isPressurizingMode() {
        return pressurizingMode;
    }
    // ======================== Pressure / Purity ========================

    /*
    public int getPressure() {
        return pressure;
    }

    public int getPurity() {
        return purity;
    }*/

    public void onRecipeCompleted() {
        List<GTVoidTechTraceabilityPredicate.IFilterHatch> filters = getAbilities(GTVoidTechTraceabilityPredicate.FILTER_HATCH_ABILITY);
        boolean hasFilter = !filters.isEmpty() && filters.get(0).hasValidFilter();
        if (hasFilter) {
            filters.get(0).damageFilter(1);
        }
        int loss = hasFilter ? PURITY_LOSS_WITH_FILTER : PURITY_LOSS_AFTER_RECIPE;
        purity = Math.max(0, purity - loss);
        markDirty();
    }

    /** Кнопка GUI: включает/выключает режим повышения давления */
    public void togglePressurizingMode() {
        if (getWorld() == null || getWorld().isRemote) return;
        if (!isStructureFormed()) {
            sendMessage("gtvoidtech.gui.hif.msg.no_structure");
            return;
        }

        if (!pressurizingMode) {
            String reasonKey = getPressurizeFailReason();
            if (reasonKey != null) {
                sendMessage("gtvoidtech.gui.hif.msg.cannot_start", new TextComponentTranslation(reasonKey));
                return;
            }
            pressurizingMode = true;
            pressurizeTimer = 0;
            sendMessage("gtvoidtech.gui.hif.msg.mode_on");
        } else {
            pressurizingMode = false;
            pressurizeTimer = 0;
            dumpTimer = 0;
            sendMessage("gtvoidtech.gui.hif.msg.mode_off", argonBuffer);
        }
        markDirty();
    }

    private void sendMessage(String langKey, Object... args) {
        if (getWorld() == null || getWorld().isRemote || getWorld().getMinecraftServer() == null) return;
        TextComponentTranslation prefix = new TextComponentTranslation("[HIF] ");
        prefix.appendSibling(new TextComponentTranslation(langKey, args));
        getWorld().getMinecraftServer().getPlayerList().sendMessage(prefix);
    }

    /** Возвращает причину отказа или null если всё ок */
    private String getPressurizeFailReason() {
        if (!hasEnoughEnergy()) return "gtvoidtech.gui.hif.fail.no_energy";
        if (!hasAnyArgon()) return "gtvoidtech.gui.hif.fail.no_argon";
        if (!hasFullArgonHatch()) return "gtvoidtech.gui.hif.fail.hatch_not_full";
        return null;
    }

    private boolean hasAnyArgon() {
        for (IFluidTank tank : getAbilities(MultiblockAbility.IMPORT_FLUIDS)) {
            FluidStack content = tank.getFluid();
            if (content != null && content.amount > 0 && content.getFluid() == Materials.Argon.getFluid()) {
                return true;
            }
        }
        return false;
    }

    /** Проверка: есть энергия, есть аргон и hatch с аргоном полностью полон */
    private boolean canPressurize() {
        if (!isStructureFormed()) return false;
        if (!hasEnoughEnergy()) return false;
        return hasFullArgonHatch();
    }

    private boolean hasEnoughEnergy() {
        long total = 0;
        var hatches = getAbilities(MultiblockAbility.INPUT_ENERGY);
        if (hatches.isEmpty()) return false;
        for (var energy : hatches) {
            if (energy == null) continue;
            try {
                total += energy.getEnergyStored();
            } catch (Exception ignored) {
                // fallback: если метод недоступен, считаем что энергия есть
                return true;
            }
        }
        return total >= ENERGY_PER_PRESSURIZE;
    }

    /** Hatch с аргоном должен быть полностью заполнен (capacity == amount) */
    private boolean hasFullArgonHatch() {
        for (IFluidTank tank : getAbilities(MultiblockAbility.IMPORT_FLUIDS)) {
            FluidStack content = tank.getFluid();
            if (content == null || content.amount <= 0) continue;
            if (content.getFluid() != Materials.Argon.getFluid()) continue;
            // Объём не важен — важно, что hatch полон
            if (content.amount >= tank.getCapacity()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void update() {
        super.update();
        if (getWorld() == null || getWorld().isRemote) return;
        if (!isStructureFormed()) return;

        // Проверяем наличие рабочего фильтра в люке
        List<GTVoidTechTraceabilityPredicate.IFilterHatch> filters =
                getAbilities(GTVoidTechTraceabilityPredicate.FILTER_HATCH_ABILITY);
        GTVoidTechTraceabilityPredicate.IFilterHatch activeFilter =
                (!filters.isEmpty() && filters.get(0).hasValidFilter()) ? filters.get(0) : null;

        // Пассивное повышение чистоты на +1% от фильтра (если чистота ниже потолка катушек)
        int maxPurity = getMaxPurity();
        if (activeFilter != null && purity < maxPurity) {
            filterRegenTimer++;
            if (filterRegenTimer >= FILTER_REGEN_INTERVAL) {
                filterRegenTimer = 0;
                purity = Math.min(maxPurity, purity + 1);
                activeFilter.damageFilter(1);
                markDirty();
            }
        } else {
            filterRegenTimer = 0;
        }

        if (pressurizingMode) {
            pressurizeTimer++;
            if (pressurizeTimer >= PRESSURIZE_INTERVAL) {
                pressurizeTimer = 0;
                doPressurizeCycle();
            }
        } else {
            // Режим выключен — сливаем буфер в output
            dumpTimer++;
            if (dumpTimer >= PRESSURIZE_INTERVAL) {
                dumpTimer = 0;
                dumpBufferToOutput();
            }
            // Чистота падает только если в буфере меньше 50% газа И нет активного фильтра
            int target = getTargetBuffer();
            boolean hasHalfBuffer = target > 0 && argonBuffer >= target / 2;
            if (!hasHalfBuffer && activeFilter == null && purity > 0) {
                purityDecayTimer++;
                if (purityDecayTimer >= PURITY_DECAY_INTERVAL) {
                    purityDecayTimer = 0;
                    purity = Math.max(0, purity - 1);
                    markDirty();
                }
            } else {
                purityDecayTimer = 0;
            }
        }
    }

    private void doPressurizeCycle() {
        int maxPurity = getMaxPurity();
        if (pressure >= MAX_PRESSURE && wasFullyDumped && !purityGrantedThisCycle) {
            if (purity < maxPurity) {
                purity = Math.min(maxPurity, purity + PURITY_PER_FULL_PRESSURE);
                purityGrantedThisCycle = true;
                wasFullyDumped = false;
                sendMessage("gtvoidtech.gui.hif.msg.purity_gain", PURITY_PER_FULL_PRESSURE, purity);
            } else {
                purityGrantedThisCycle = true;
                wasFullyDumped = false;
            }
            markDirty();
        }

        if (!canPressurize()) {
            pressurizingMode = false;
            markDirty();
            return;
        }
        if (!consumeEnergy(ENERGY_PER_PRESSURIZE)) {
            pressurizingMode = false;
            markDirty();
            return;
        }
        if (!drainArgon(ARGON_PER_SECOND, false)) {
            pressurizingMode = false;
            markDirty();
            return;
        }

        argonBuffer += ARGON_PER_SECOND;
        updatePressureFromBuffer();
        int target = getTargetBuffer();
        if (argonBuffer > target) {
            argonBuffer = target;
        }
        markDirty();
    }

    /** Давление в % от целевого буфера (ёмкость hatch * 2) */
    private void updatePressureFromBuffer() {
        int target = getTargetBuffer();
        if (target <= 0) {
            pressure = 0;
            return;
        }
        long p = (long) argonBuffer * MAX_PRESSURE / target;
        pressure = (int) Math.min(MAX_PRESSURE, p);
    }

    /** Целевой буфер при 100% = ёмкость argon input hatch * 2 */
    private int getTargetBuffer() {
        for (IFluidTank tank : getAbilities(MultiblockAbility.IMPORT_FLUIDS)) {
            FluidStack content = tank.getFluid();
            if (content != null && content.getFluid() == Materials.Argon.getFluid()) {
                return tank.getCapacity() * PRESSURE_MULTIPLIER;
            }
            // Даже пустой hatch с аргоном (после слива) — берём первый подходящий по ёмкости
        }
        // Fallback: первый fluid hatch
        var inputs = getAbilities(MultiblockAbility.IMPORT_FLUIDS);
        if (!inputs.isEmpty()) {
            return inputs.get(0).getCapacity() * PRESSURE_MULTIPLIER;
        }
        return 16000 * PRESSURE_MULTIPLIER;
    }

    /** Сливает порцию буфера в output hatch. Останавливается, если нет места. */
    private void dumpBufferToOutput() {
        if (argonBuffer <= 0) return;
        var outputs = getAbilities(MultiblockAbility.EXPORT_FLUIDS);
        if (outputs.isEmpty()) return;

        IFluidTank output = outputs.get(0);
        int toDump = Math.min(DUMP_PER_SECOND, argonBuffer);

        // < 95% purity → Dirty Argon, иначе обычный Argon
        net.minecraftforge.fluids.Fluid outFluid = (purity < 95) ? VTMaterials.DirtyArgon.getFluid() :
                Materials.Argon.getFluid();
        FluidStack stack = new FluidStack(outFluid, toDump);

        int filled = output.fill(stack, true);
        if (filled > 0) {
            argonBuffer -= filled;
            updatePressureFromBuffer();
            if (argonBuffer <= 0) {
                wasFullyDumped = true;
                purityGrantedThisCycle = false; // разрешаем следующий прирост при повторном 100%
            }
            markDirty();
        }
    }

    private boolean consumeEnergy(long amount) {
        long remaining = amount;
        for (var energy : getAbilities(MultiblockAbility.INPUT_ENERGY)) {
            if (energy == null) continue;
            long stored = energy.getEnergyStored();
            long take = Math.min(stored, remaining);
            if (take > 0) {
                energy.removeEnergy(take);
                remaining -= take;
                if (remaining <= 0) return true;
            }
        }
        return remaining <= 0;
    }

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
        // 1. Проверка чистоты газа (QualityProperty, по умолчанию 100%)
        int requiredQuality = recipe.hasProperty(HIF_QualityProperty.getInstance())
                ? recipe.getProperty(HIF_QualityProperty.getInstance(), 80)
                : getMaxPurity();
        if (purity < requiredQuality) {
            return false;
        }

        // 2. Проверка давления (PressureProperty)
        if (recipe.hasProperty(HIF_PressureProperty.getInstance())) {
            int requiredPressure = recipe.getProperty(HIF_PressureProperty.getInstance(), 0);
            if (pressure < requiredPressure) {
                return false;
            }
        }

        // 3. Проверка температуры катушек (TemperatureProperty)
        if (recipe.hasProperty(HIF_TemperatureProperty.getInstance())) {
            int requiredTemp = recipe.getProperty(HIF_TemperatureProperty.getInstance(), 0);
            if (coilTemperature < requiredTemp) {
                return false;
            }
        }

        return super.checkRecipe(recipe, consumeIfSuccess);
    }

    // ======================== Recipe Logic HIFRecipeLogic========================

    private static class HIFRecipeLogic extends GCYMMultiblockRecipeLogic {

        public HIFRecipeLogic(RecipeMapMultiblockController tile) {
            super(tile);
        }

        @Override
        protected void updateRecipeProgress() {
            if (canRecipeProgress && drawEnergy(recipeEUt, true)) {
                if (metaTileEntity instanceof VTHotIsostaticFurnace && previousRecipe != null) {
                    VTHotIsostaticFurnace hif = (VTHotIsostaticFurnace) metaTileEntity;
                    int requiredQuality = previousRecipe.hasProperty(HIF_QualityProperty.getInstance())
                            ? previousRecipe.getProperty(HIF_QualityProperty.getInstance(), 80)
                            : hif.getMaxPurity();

                    // Если чистота упала ниже требования текущего рецепта — прерываем процесс!
                    if (hif.purity < requiredQuality) {
                        this.invalidate();
                        return;
                    }
                }
            }
            super.updateRecipeProgress();
        }

        @Override
        protected void completeRecipe() {
            super.completeRecipe();
            if (metaTileEntity instanceof VTHotIsostaticFurnace) {
                ((VTHotIsostaticFurnace) metaTileEntity).onRecipeCompleted();
            }
        }
    }

    @Override
    protected Widget getFlexButton(int x, int y, int width, int height) {
        return new ToggleButtonWidget(x, y, width, height,
                VTTextures.PRESSURE_MODE,
                this::isPressurizingMode,
                pressed -> togglePressurizingMode())
                .setTooltipText("gtvoidtech.gui.hif.pressurize.tooltip");
    }


    @Override
    protected void addDisplayText(List<ITextComponent> textList) {
        super.addDisplayText(textList);

        if (isStructureFormed()) {
            textList.add(new TextComponentString(
                    TextFormatting.GRAY + I18n.format("gtvoidtech.gui.hif.pressure") + ": " + TextFormatting.AQUA +
                            pressure + "/" + MAX_PRESSURE));

            int maxPurity = getMaxPurity();

            TextFormatting color = (maxPurity > 0 && purity >= maxPurity) ? TextFormatting.GREEN : TextFormatting.RED;
            textList.add(new TextComponentString(
                    TextFormatting.GRAY + I18n.format("gtvoidtech.gui.hif.purity") + ": "
                            + color + purity + "/" + maxPurity + "%"));

            textList.add(new TextComponentString(
                    TextFormatting.GRAY + I18n.format("gtvoidtech.gui.hif.argon_buffer") + ": " + TextFormatting.WHITE +
                            argonBuffer + " / " + getTargetBuffer() + " mB"));

            TextFormatting modeColor = pressurizingMode ? TextFormatting.GREEN : TextFormatting.DARK_GRAY;
            String mode = pressurizingMode ? I18n.format("gtvoidtech.gui.hif.mode.on") :
                    I18n.format("gtvoidtech.gui.hif.mode.off");

            textList.add(new TextComponentString(
                    TextFormatting.GRAY + I18n.format("gtvoidtech.gui.hif.pressurize_mode") + ": " + modeColor + mode));

            if (!pressurizingMode && argonBuffer > 0) {
                textList.add(new TextComponentString(
                        TextFormatting.YELLOW + I18n.format("gtvoidtech.gui.hif.dumping")));
            }
            if (pressure <= 0 && purity > 0) {
                textList.add(new TextComponentString(
                        TextFormatting.RED + I18n.format("gtvoidtech.gui.hif.purity_decaying")));
            }

        }
    }

    // ======================== Structure (как в репозитории) ========================

    @Override
    protected @NotNull BlockPattern createStructurePattern() {
        return FactoryBlockPattern.start()
                .aisle(" CCCCC ", " CPEDC ", " CQMQC ", " CQQQC ", " CQQQC ", "  CCC  ", "       ", "       ",
                        "       ", "       ")
                .aisle("CQQQQQC", "CHHHHHC", "CKKKKKC", "CKKKKKC", "CHHHHHC", " CQQQC ", "   F   ", "   F   ", "   F   ", "   C   ")
                .aisle("CQQQQQC", "QHHHHHQ", "QKAAAKQ", "QKAAAKQ", "QHHHHHQ", "CQQQQQC", "       ", "       ", "       ", "   C   ")
                .aisle("CQQQQQC", "QHHHHHQ", "IKAAAKO", "QKAAAKQ", "QHHJHHQ", "CQQJQQC", " F Y F ", " F J F ", " F J F ", " CCLCC ")
                .aisle("CQQQQQC", "QHHHHHQ", "QKAAAKQ", "QKAAAKQ", "QHHHHHQ", "CQQQQQC", "       ", "       ", "       ", "   C   ")
                .aisle("CQQQQQC", "CHHHHHC", "CKKKKKC", "CKKKKKC", "CHHHHHC", " CQQQC ", "   C   ", "   C   ", "   C   ", "   C   ")
                .aisle(" CCCCC ", " CQQQC ", " CQSQC ", " CQQQC ", " CQQQC ", "  CCC  ", "       ", "       ", "       ", "       ")
                .where(' ', any())
                .where('C', states(getCasingState1())
                        .or(abilities(GTVoidTechTraceabilityPredicate.FILTER_HATCH_ABILITY).setMaxGlobalLimited(1)))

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
                .where('K', GTVoidTechTraceabilityPredicate.minTempCoils(4500))
                .where('A', air())
                .build();
    }

    @Override
    protected void formStructure(PatternMatchContext context) {
        super.formStructure(context);
        Object coilType = context.get("CoilType");

        if (coilType instanceof IHeatingCoilBlockStats) {
            this.coilTemperature = ((IHeatingCoilBlockStats) coilType).getCoilTemperature();
        } else {
            this.coilTemperature = 4500; // Базовая температура для Molybdenum Disilicide
        }
        if (this.purity > getMaxPurity()) { this.purity = getMaxPurity(); }

    }
    public int getMaxPurity() {
        if (coilTemperature >= 9000) return 100; // Tritanium / Americium и выше
        if (coilTemperature >= 7200) return 95;  // Trinium
        if (coilTemperature >= 5400) return 90;  // Naquadah
        if (coilTemperature >= 4500) return 80;  // Molybdenum Disilicide (минимальные катушки для печи)
        return 0;
    }

    @Override
    public void invalidateStructure() {
        super.invalidateStructure();
        this.coilTemperature = 0;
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
        data.setBoolean("HIFPressurizing", pressurizingMode);
        data.setInteger("HIFArgonBuffer", argonBuffer);
        return data;
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        this.pressure = data.getInteger("HIFPressure");
        this.purity = data.getInteger("HIFPurity");
        this.pressurizingMode = data.getBoolean("HIFPressurizing");
        this.argonBuffer = data.getInteger("HIFArgonBuffer");
    }
}
