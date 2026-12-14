package ricky.ceu.gtvoidtech.common.metatileentities.machines;

import static gregtech.common.blocks.MetaBlocks.WIRE_COIL;
import static ricky.ceu.gtvoidtech.api.util.VTDataCodes.SYNC_CASING_TIER;

import java.util.ArrayList;
import java.util.List;

import gregtech.api.capability.IHeatingCoil;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.GTValues;
import gregtech.api.block.IHeatingCoilBlockStats;
import gregtech.api.capability.IMultipleTankHandler;
import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.ModularUI;
import gregtech.api.gui.widgets.AdvancedTextWidget;
import gregtech.api.gui.widgets.IndicatorImageWidget;
import gregtech.api.gui.widgets.ScrollableListWidget;
import gregtech.api.gui.widgets.SliderWidget;
import gregtech.api.gui.widgets.ToggleButtonWidget;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.pattern.MultiblockShapeInfo;
import gregtech.api.pattern.PatternMatchContext;
import gregtech.api.recipes.Recipe;
import gregtech.api.unification.material.Materials;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;
import gregtech.common.blocks.BlockWireCoil;
import gregtech.common.blocks.MetaBlocks;
import gregtech.common.metatileentities.MetaTileEntities;

import gregicality.multiblocks.common.block.GCYMMetaBlocks;
import gregicality.multiblocks.common.block.blocks.BlockUniqueCasing;

import ricky.ceu.gtvoidtech.api.metatileentity.VTMultiblockController;
import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.api.recipes.properties.HIF_PressureDeviationProperty;
import ricky.ceu.gtvoidtech.api.recipes.properties.HIF_PressureProperty;
import ricky.ceu.gtvoidtech.api.recipes.properties.HIF_QualityProperty;
import ricky.ceu.gtvoidtech.api.recipes.properties.HIF_TemperatureProperty;
import ricky.ceu.gtvoidtech.api.render.VTTextures;
import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.api.util.GTVoidTechTraceabilityPredicate;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockUniqueCasings;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockWireCoil;
import ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities;

public class VTHotIsostaticFurnace extends VTMultiblockController implements IHeatingCoil {

    public static final int ARGON_PER_PRESSURE = 1000;
    public static final int PRESSURIZE_INTERVAL = 20;
    public static final int ARGON_PER_SECOND = 10000;
    public static final int PURITY_PER_FULL_PRESSURE = 20;
    public static final int PURITY_DECAY_INTERVAL = 40;
    public static final int FILTER_REGEN_INTERVAL = 100;
    public static final int AMBIENT_TEMP = 300;
    public static final long ENERGY_PER_PRESSURIZE = GTValues.VA[GTValues.EV];
    public static int graphiteCoilTemperature = VTBlockWireCoil.CoilType.GRAPHITE_COIL.getTemperature();

    @Override
    public int getCurrentTemperature() {
        return this.currentTemperature;
    }

    // Характеристики рабочих газов камеры
    public enum GasProfile {

        NONE("None", 1.0, 0),
        NITROGEN("Nitrogen", 1.0, 85),
        ARGON("Argon", 1.25, 100),
        HI_PRESSURE_ARGON("High-Pressure Argon", 1.4, 100),
        HELIUM("Helium", 1.6, 100),
        XENON("Xenon", 1.8, 100);

        public final String displayName;
        public final double thermalMultiplier;
        public final int maxGasPurity;

        GasProfile(String displayName, double thermalMultiplier, int maxGasPurity) {
            this.displayName = displayName;
            this.thermalMultiplier = thermalMultiplier;
            this.maxGasPurity = maxGasPurity;
        }
    }

    private int casingTier = 0;
    private int coilTemperature = 0;

    // Текущие и целевые значения (регулируются слайдерами)
    private int targetPressure = 5;
    private int currentPressure = 5;
    private int targetTemperature = AMBIENT_TEMP;
    private int currentTemperature = AMBIENT_TEMP;

    private int purity = 0;
    private int argonBuffer = 0;
    private boolean pressurizingMode = false;
    private GasProfile activeGas = GasProfile.NONE;

    private boolean wasFullyDumped = true;
    private boolean purityGrantedThisCycle = false;

    private int pressurizeTimer = 0;
    private int dumpTimer = 0;
    private int purityDecayTimer = 0;
    private int filterRegenTimer = 0;

    private boolean hasGraphiteCoil = false;

    public VTHotIsostaticFurnace(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId, VTRecipeMaps.HOT_ISOSTATIC_FURNACE);
        this.recipeMapWorkable = new HIFRecipeLogic(this);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new VTHotIsostaticFurnace(metaTileEntityId);
    }

    public int getMaxPressure() {
        int idx = Math.max(0, Math.min(casingTier, GTVoidTechTraceabilityPredicate.HIF_PRESSURE_LIMITS.length - 1));
        return GTVoidTechTraceabilityPredicate.HIF_PRESSURE_LIMITS[idx];
    }

    public int getMaxPurity() {
        int coilCap = 0;
        if (coilTemperature >= 9000) coilCap = 100;
        else if (coilTemperature >= 7200) coilCap = 95;
        else if (coilTemperature >= 5400) coilCap = 90;
        else if (coilTemperature >= graphiteCoilTemperature) coilCap = hasGraphiteCoil ? 85 : 80;

        if (activeGas != GasProfile.NONE) {
            int gasCap = activeGas.maxGasPurity;
            if (hasGraphiteCoil && activeGas == GasProfile.NITROGEN) {
                gasCap -= 10; // Графит при нагреве в азоте теряет чистоту атмосферы
            }
            return Math.min(coilCap, gasCap);
        }
        return coilCap;
    }

    @Override
    protected void formStructure(PatternMatchContext context) {
        super.formStructure(context);
        this.casingTier = context.getOrDefault(GTVoidTechTraceabilityPredicate.HIF_CASING_TIER_KEY, 0);

        Object coilType = context.get("CoilType");
        this.hasGraphiteCoil = (coilType ==
                ricky.ceu.gtvoidtech.common.block.blocks.VTBlockWireCoil.CoilType.GRAPHITE_COIL);
        if (coilType instanceof IHeatingCoilBlockStats) {
            this.coilTemperature = ((IHeatingCoilBlockStats) coilType).getCoilTemperature();
        } else {
            this.coilTemperature = graphiteCoilTemperature;
        }

        if (this.targetPressure > getMaxPressure()) this.targetPressure = getMaxPressure();
        if (this.currentPressure > getMaxPressure()) this.currentPressure = getMaxPressure();
        if (this.targetTemperature > this.coilTemperature) this.targetTemperature = this.coilTemperature;
        if (this.purity > getMaxPurity()) this.purity = getMaxPurity();
        if (getWorld() != null && !getWorld().isRemote) {
            if (getWorld() != null && !getWorld().isRemote && getOffsetTimer() > 0) {
                writeCustomData(SYNC_CASING_TIER, buf -> {
                    buf.writeInt(this.casingTier);
                    buf.writeInt(this.coilTemperature);
                });
            }
        }
    }

    @Override
    public void receiveCustomData(int dataId, PacketBuffer buf) {
        super.receiveCustomData(dataId, buf);
        if (dataId == SYNC_CASING_TIER) {
            this.casingTier = buf.readInt();
            this.coilTemperature = buf.readInt();
            scheduleRenderUpdate();
        }
    }

    @Override
    public void invalidateStructure() {
        super.invalidateStructure();
        this.coilTemperature = 0;
        this.casingTier = 0;
        this.pressurizingMode = false;
        this.hasGraphiteCoil = false;
    }

    // ======================== Логика камеры (Давление, Температура, Газы) ========================

    @Override
    public void update() {
        super.update();
        if (getWorld() == null || getWorld().isRemote) return;
        if (!isStructureFormed()) return;

        // Проверяем наличие рабочего фильтра в люке
        List<GTVoidTechTraceabilityPredicate.IFilterHatch> filters = getAbilities(
                GTVoidTechTraceabilityPredicate.FILTER_HATCH_ABILITY);
        GTVoidTechTraceabilityPredicate.IFilterHatch activeFilter = (!filters.isEmpty() &&
                filters.get(0).hasValidFilter()) ? filters.get(0) : null;

        boolean hasGasAndPressure = argonBuffer > 0 && currentPressure > 5 && activeGas != GasProfile.NONE;

        int maxPurity = getMaxPurity();
        if (activeFilter != null && hasGasAndPressure && purity < maxPurity) {
            filterRegenTimer++;
            if (filterRegenTimer >= FILTER_REGEN_INTERVAL) {
                filterRegenTimer = 1;
                purity = Math.min(maxPurity, purity + 1);
                activeFilter.damageFilter(1);
                markDirty();
            }
        } else {
            filterRegenTimer = 0;
        }

        // 2. Плавный нагрев и остывание камеры к targetTemperature
        if (getOffsetTimer() % 20 == 0) {
            updateChamberTemperature();
        }

        // 3. Нагнетание или сброс давления
        if (pressurizingMode) {
            pressurizeTimer++;
            if (pressurizeTimer >= PRESSURIZE_INTERVAL) {
                pressurizeTimer = 0;
                doPressurizeCycle();
            }
        } else {
            dumpTimer++;
            if (dumpTimer >= PRESSURIZE_INTERVAL) {
                dumpTimer = 0;
                dumpBufferToOutput();
            }
        }

        // 4. Падение чистоты, если НЕТ газа и давления И НЕТ активного фильтра
        if (!hasGasAndPressure && activeFilter == null && purity > 0) {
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

    private void updateChamberTemperature() {
        if (currentTemperature == targetTemperature) return;

        double gasMult = activeGas != GasProfile.NONE ? activeGas.thermalMultiplier : 1.0;
        if (hasGraphiteCoil && activeGas != GasProfile.NONE && activeGas != GasProfile.NITROGEN) {
            gasMult *= 1.25;
        }
        int step = Math.max(5, (int) Math.round(15 * gasMult));

        if (currentTemperature < targetTemperature) {
            if (consumeEnergy(GTValues.VA[GTValues.HV])) {
                currentTemperature = Math.min(targetTemperature, currentTemperature + step);
                markDirty();
            }
        } else {
            int coolStep = Math.max(3, step / 2);
            currentTemperature = Math.max(targetTemperature, currentTemperature - coolStep);
            markDirty();
        }
    }

    private void doPressurizeCycle() {
        int targetBuf = targetPressure * ARGON_PER_PRESSURE;
        if (argonBuffer >= targetBuf) {
            argonBuffer = targetBuf;
            currentPressure = targetPressure;
            grantPurityIfEligible();
            markDirty();
            return;
        }

        // Если в камере уже есть газ, не позволяем подмешивать другой — требуем только activeGas
        GasProfile gasToDrain = (argonBuffer > 0 && activeGas != GasProfile.NONE)
                ? activeGas
                : detectInputGas();

        if (gasToDrain == GasProfile.NONE || !consumeEnergy(ENERGY_PER_PRESSURIZE)) {
            pressurizingMode = false;
            markDirty();
            return;
        }

        if (drainWorkingGas(ARGON_PER_SECOND, gasToDrain)) {
            this.activeGas = gasToDrain;
            argonBuffer = Math.min(targetBuf, argonBuffer + ARGON_PER_SECOND);
            currentPressure = Math.max(5, argonBuffer / ARGON_PER_PRESSURE);
            grantPurityIfEligible();
            markDirty();
        } else {
            pressurizingMode = false;
            markDirty();
        }
    }

    private void grantPurityIfEligible() {
        int maxPurity = getMaxPurity();
        if (currentPressure >= targetPressure && targetPressure >= 150 && wasFullyDumped && !purityGrantedThisCycle) {
            if (purity < maxPurity) {
                purity = Math.min(maxPurity, purity + PURITY_PER_FULL_PRESSURE);
                sendMessage("gtvoidtech.gui.hif.msg.purity_gain", PURITY_PER_FULL_PRESSURE, purity);
            }
            purityGrantedThisCycle = true;
            wasFullyDumped = false;
        }
    }

    private void dumpBufferToOutput() {
        if (argonBuffer <= 0) {
            if (currentPressure > 5) {
                currentPressure = 5;
                markDirty();
            }
            if (!wasFullyDumped) {
                wasFullyDumped = true;
                purityGrantedThisCycle = false;
                activeGas = GasProfile.NONE;
                markDirty();
            }
            return;
        }
        int toDump = Math.min(ARGON_PER_SECOND, argonBuffer);
        int filled = fillDirtyGasToOutput(toDump);
        if (filled > 0) {
            argonBuffer -= filled;
            currentPressure = Math.max(5, argonBuffer / ARGON_PER_PRESSURE);
            if (argonBuffer <= 0) {
                argonBuffer = 0;
                currentPressure = 5;
                wasFullyDumped = true;
                purityGrantedThisCycle = false;
                activeGas = GasProfile.NONE;
            }
            markDirty();
        }
    }

    private GasProfile detectInputGas() {
        IMultipleTankHandler inputs = getInputFluidInventory();
        if (inputs == null) return GasProfile.NONE;
        for (int i = 0; i < inputs.getTanks(); i++) {
            FluidStack fs = inputs.getTankAt(i).getFluid();
            if (fs == null || fs.amount <= 0) continue;
            if (fs.isFluidEqual(VTMaterials.HiPressureArgon.getFluid(1))) return GasProfile.HI_PRESSURE_ARGON;
            if (fs.isFluidEqual(Materials.Argon.getFluid(1))) return GasProfile.ARGON;
            if (fs.isFluidEqual(Materials.Helium.getFluid(1))) return GasProfile.HELIUM;
            if (fs.isFluidEqual(Materials.Xenon.getFluid(1))) return GasProfile.XENON;
            if (fs.isFluidEqual(Materials.Nitrogen.getFluid(1))) return GasProfile.NITROGEN;
        }
        return GasProfile.NONE;
    }

    private boolean drainWorkingGas(int amount, GasProfile profile) {
        IMultipleTankHandler inputs = getInputFluidInventory();
        if (inputs == null) return false;
        FluidStack targetFluid = getFluidForProfile(profile, amount);
        if (targetFluid == null) return false;
        FluidStack drained = inputs.drain(targetFluid, true);
        return drained != null && drained.amount >= amount;
    }

    @Nullable
    private FluidStack getFluidForProfile(GasProfile profile, int amount) {
        switch (profile) {
            case HI_PRESSURE_ARGON:
                return VTMaterials.HiPressureArgon.getFluid(amount);
            case ARGON:
                return Materials.Argon.getFluid(amount);
            case HELIUM:
                return Materials.Helium.getFluid(amount);
            case XENON:
                return Materials.Xenon.getFluid(amount);
            case NITROGEN:
                return Materials.Nitrogen.getFluid(amount);
            default:
                return null;
        }
    }

    private int fillDirtyGasToOutput(int amount) {
        IMultipleTankHandler outputs = getOutputFluidInventory();
        if (outputs == null || activeGas == GasProfile.NONE) return 0;

        // Возвращает газ из камеры в fluid output hatch
        FluidStack outputGas = getFluidForProfile(activeGas, amount);

        if (outputGas == null) return 0;
        return outputs.fill(outputGas, true);
    }

    private boolean consumeEnergy(long amount) {
        if (energyContainer == null || energyContainer.getEnergyStored() < amount) return false;
        energyContainer.changeEnergy(-amount);
        return true;
    }

    public void togglePressurizingMode() {
        if (getWorld() == null || getWorld().isRemote) return;
        if (!isStructureFormed()) {
            sendMessage("gtvoidtech.gui.hif.msg.no_structure");
            return;
        }
        pressurizingMode = !pressurizingMode;
        pressurizeTimer = 0;
        dumpTimer = 0;
        markDirty();
    }

    public boolean isPressurizingMode() {
        return pressurizingMode;
    }

    // ======================== Проверка рецептов и механика рисков ========================
    @Override
    public boolean checkRecipe(@NotNull Recipe recipe, boolean consumeIfSuccess) {
        // 1. Проверка чистоты газа
        int requiredQuality = recipe.hasProperty(HIF_QualityProperty.getInstance()) ?
                recipe.getProperty(HIF_QualityProperty.getInstance(), 80) : getMaxPurity();
        if (purity < requiredQuality) return false;
        // 2. Проверка текущей температуры камеры (должна соответствовать требованию рецепта ±25K)
        if (recipe.hasProperty(HIF_TemperatureProperty.getInstance())) {
            int requiredTemp = recipe.getProperty(HIF_TemperatureProperty.getInstance(), AMBIENT_TEMP);
            if (Math.abs(currentTemperature - requiredTemp) > 25) {
                return false;
            }
        }
        // 3. Проверка давления (точное или с допустимым отклонением до 30%)
        if (recipe.hasProperty(HIF_PressureProperty.getInstance())) {
            int reqP = recipe.getProperty(HIF_PressureProperty.getInstance(), 5);
            boolean allowDev = Boolean.TRUE.equals(
                    recipe.getProperty(HIF_PressureDeviationProperty.getInstance(), false));
            double diffRatio = Math.abs(currentPressure - reqP) / (double) Math.max(1, reqP);
            if (!allowDev) {
                // Без флага отклонения допускаем только погрешность ±2%
                if (diffRatio > 0.02) return false;
            } else {
                // С флагом отклонения допускаем разницу до 30%
                if (diffRatio > 0.30) return false;
            }
        }
        return super.checkRecipe(recipe, consumeIfSuccess);
    }

    public void onRecipeCompleted() {
        List<GTVoidTechTraceabilityPredicate.IFilterHatch> filters = getAbilities(
                GTVoidTechTraceabilityPredicate.FILTER_HATCH_ABILITY);
        boolean hasFilter = !filters.isEmpty() && filters.get(0).hasValidFilter();
        if (hasFilter) {
            filters.get(0).damageFilter(1);
        }
        purity = Math.max(0, purity - 1);
        markDirty();
    }

    // ======================== GUI со слайдерами ========================
    @Override
    protected ModularUI.Builder createUITemplate(EntityPlayer entityPlayer) {
        int width = 216;
        int height = 250;

        ModularUI.Builder builder = ModularUI.builder(GuiTextures.BACKGROUND, width, height);

        // Дисплей статуса сверху (как в VTMultiblockController)
        builder.image(4, 4, width - 8, 105, GuiTextures.DISPLAY);

        // Индикатор работы (шестерёнка) в правом нижнем углу дисплея
        builder.widget(new IndicatorImageWidget(width - 24, 89, 17, 17, getLogo())
                .setWarningStatus(getWarningLogo(), this::addWarningText)
                .setErrorStatus(getErrorLogo(), this::addErrorText));

        ScrollableListWidget scrollList = new ScrollableListWidget(8, 8, width - 32, 97);
        scrollList.addWidget(new AdvancedTextWidget(0, 0, this::addDisplayText, 0xFFFFFF)
                .setMaxWidthLimit(width - 36)
                .setClickHandler(this::handleDisplayClick));
        builder.widget(scrollList);

        // Кнопка питания справа
        builder.widget(new ToggleButtonWidget(width - 25, 68, 18, 18,
                GuiTextures.BUTTON_POWER, this.recipeMapWorkable::isWorkingEnabled,
                this.recipeMapWorkable::setWorkingEnabled));

        // Кнопка переключения нагнетания давления над кнопкой питания
        builder.widget(new ToggleButtonWidget(width - 25, 46, 18, 18,
                VTTextures.PRESSURE_MODE,
                this::isPressurizingMode,
                pressed -> togglePressurizingMode())
                        .setTooltipText("gtvoidtech.gui.hif.pressurize.tooltip"));

        // Слайдер целевого давления (от 5 до maxPressure)
        builder.widget(new SliderWidget("gtvoidtech.gui.hif.slider.pressure", 8, 113, width - 16, 18,
                5.0f, (float) Math.max(5, getMaxPressure()), (float) targetPressure,
                val -> {
                    this.targetPressure = Math.round(val);
                    markDirty();
                }));

        // Слайдер целевой температуры (от 300K до coilTemperature)
        builder.widget(new SliderWidget("gtvoidtech.gui.hif.slider.temp", 8, 134, width - 16, 18,
                (float) AMBIENT_TEMP, (float) Math.max(AMBIENT_TEMP, coilTemperature), (float) targetTemperature,
                val -> {
                    this.targetTemperature = Math.round(val);
                    markDirty();
                }));

        // Инвентарь игрока снизу (центрированный)
        builder.bindPlayerInventory(entityPlayer.inventory, GuiTextures.SLOT, 27, 166);

        return builder;
    }

    @Override
    protected void addDisplayText(List textList) {
        super.addDisplayText(textList);
        if (!isStructureFormed()) return;
        textList.add(new TextComponentString(
                TextFormatting.GRAY + "Давление: " + TextFormatting.AQUA + currentPressure + " / " + targetPressure +
                        TextFormatting.DARK_GRAY + " (Макс: " + getMaxPressure() + " бар)"));
        textList.add(new TextComponentString(
                TextFormatting.GRAY + "Температура: " + TextFormatting.GOLD + currentTemperature + "K / " +
                        targetTemperature + "K" + TextFormatting.DARK_GRAY + " (Катушка: " + coilTemperature + "K)"));
        int maxP = getMaxPurity();
        TextFormatting pColor = (maxP > 0 && purity >= maxP) ? TextFormatting.GREEN : TextFormatting.YELLOW;
        textList.add(new TextComponentString(
                TextFormatting.GRAY + "Чистота: " + pColor + purity + "/" + maxP + "%" + TextFormatting.GRAY +
                        " | Газ: " + TextFormatting.AQUA + activeGas.displayName));
    }

    private void sendMessage(String langKey, Object... args) {
        if (getWorld() == null || getWorld().isRemote || getWorld().getMinecraftServer() == null) return;
        TextComponentTranslation prefix = new TextComponentTranslation("[HIF] ");
        prefix.appendSibling(new TextComponentTranslation(langKey, args));
        getWorld().getMinecraftServer().getPlayerList().sendMessage(prefix);
    }

    // ======================== Логика выполнения рецепта (Экономия EU + Риски) ========================
    private static class HIFRecipeLogic extends VTMultiblockRecipeLogic {

        private boolean ruinOutputsThisCycle = false;

        public HIFRecipeLogic(VTMultiblockController tile) {
            super(tile);
        }

        @Override
        protected void setupRecipe(Recipe recipe) {
            super.setupRecipe(recipe);
            this.ruinOutputsThisCycle = false;
            if (!(metaTileEntity instanceof VTHotIsostaticFurnace)) return;
            VTHotIsostaticFurnace hif = (VTHotIsostaticFurnace) metaTileEntity;
            World world = hif.getWorld();
            // 1. Скидка на энергию, если катушка выше требуемой температуры рецепта
            if (recipe.hasProperty(HIF_TemperatureProperty.getInstance())) {
                int reqTemp = recipe.getProperty(HIF_TemperatureProperty.getInstance(), AMBIENT_TEMP);
                if (hif.coilTemperature > reqTemp) {
                    int bonusTiers = (hif.coilTemperature - reqTemp) / 900;
                    double discount = Math.max(0.60, 1.0 - bonusTiers * 0.05);
                    this.recipeEUt = Math.max(1, (int) Math.round(this.recipeEUt * discount));
                }
            }

            // 2. Расчёт риска при отклонении давления
            if (recipe.hasProperty(HIF_PressureProperty.getInstance()) && world != null && !world.isRemote) {
                int reqP = recipe.getProperty(HIF_PressureProperty.getInstance(), 5);
                double diffRatio = Math.abs(hif.currentPressure - reqP) / (double) Math.max(1, reqP);
                if (diffRatio > 0.10) {
                    // Сильное отклонение (>10%): шанс 30% уничтожить предмет и прервать рецепт
                    if (world.rand.nextFloat() < 0.30f) {
                        world.playSound(null, hif.getPos(), SoundEvents.ENTITY_ITEM_BREAK, SoundCategory.BLOCKS, 1.0f,
                                0.8f);
                        this.invalidate();
                        return;
                    }
                } else if (diffRatio >= 0.05) {
                    // Небольшое отклонение (5% - 10%): рецепт идёт, но риск 80% не получить готовый продукт
                    if (world.rand.nextFloat() < 0.80f) {
                        this.ruinOutputsThisCycle = true;
                    }
                }
            }
        }

        @Override
        protected void updateRecipeProgress() {
            if (canRecipeProgress && drawEnergy(recipeEUt, true)) {
                if (metaTileEntity instanceof VTHotIsostaticFurnace && previousRecipe != null) {
                    VTHotIsostaticFurnace hif = (VTHotIsostaticFurnace) metaTileEntity;
                    int requiredQuality = previousRecipe.hasProperty(HIF_QualityProperty.getInstance()) ?
                            previousRecipe.getProperty(HIF_QualityProperty.getInstance(), 80) : hif.getMaxPurity();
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
            if (this.ruinOutputsThisCycle) {
                // Продукт испорчен из-за отклонения давления: очищаем выходные списки перед выдачей
                if (this.itemOutputs != null) this.itemOutputs.clear();
                if (this.fluidOutputs != null) this.fluidOutputs.clear();
                this.ruinOutputsThisCycle = false;
            }
            super.completeRecipe();
            if (metaTileEntity instanceof VTHotIsostaticFurnace) {
                ((VTHotIsostaticFurnace) metaTileEntity).onRecipeCompleted();
            }
        }
    }

    // ======================== Паттерн структуры и NBT ========================
    @Override
    protected @NotNull BlockPattern createStructurePattern() {
        return FactoryBlockPattern.start()
                .aisle("CCCCC", "CGGGC", "CGGGC", "CGGGC", "CCCCC")
                .aisle("CCCCC", "GKKKG", "G###G", "GKKKG", "CCCCC")
                .aisle("CCCCC", "GKPKG", "G#H#G", "GKPKG", "CCCCC")
                .aisle("CCCCC", "GKKKG", "G###G", "GKKKG", "CCCCC")
                .aisle("CCSCC", "CGGGC", "CGGGC", "CGGGC", "CCCCC")
                .where('S', selfPredicate())
                .where('C', GTVoidTechTraceabilityPredicate.hifPressureCasings()
                        .setMinGlobalLimited(40)
                        .or(autoAbilities(true, true, true, true, true, true, false))
                        .or(abilities(GTVoidTechTraceabilityPredicate.FILTER_HATCH_ABILITY).setMaxGlobalLimited(1)))
                .where('G', states(getGlassState()))
                .where('H', states(getHydraulicPressState()))
                .where('P', states(getPressPipeState()))
                .where('K', GTVoidTechTraceabilityPredicate.minTempCoils(graphiteCoilTemperature))
                .where('#', air())
                .build();
    }

    private static IBlockState getGlassState() {
        return MetaBlocks.TRANSPARENT_CASING.getDefaultState();
    }

    private static IBlockState getHydraulicPressState() {
        return VTMetaBlocks.UNIQUE_CASINGS.getState(VTBlockUniqueCasings.CasingType.HYDRAULIC_PRESS);
    }

    private static IBlockState getPressPipeState() {
        return VTMetaBlocks.UNIQUE_CASINGS.getState(VTBlockUniqueCasings.CasingType.PRESS_PIPE);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart sourcePart) {
        switch (casingTier) {
            case 0:
                return VTTextures.HIF_CASING_1;     // STEEL_SOLID (серый)
            case 1:
                return VTTextures.HIF_CASING_2;     // ALUMINA_ISOLATING_CASING (бежевый)
            case 2:
                return VTTextures.HIF_CASING_3;     // HSLA_STEEL_CASING (зелёный)
            case 3:
                return VTTextures.HIF_CASING_4;     // MARAGING_STEEL (тёмно-синий)
            case 4:
                return VTTextures.HIF_CASING_5;     // HASTELLOY_X_CASING (ярко-синий)
            default:
                return VTTextures.HIF_CASING_1;
        }
    }

    @SideOnly(Side.CLIENT)
    @NotNull
    @Override
    protected ICubeRenderer getFrontOverlay() {
        return Textures.ELECTRIC_FURNACE_OVERLAY;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);
        data.setInteger("TargetPressure", targetPressure);
        data.setInteger("CurrentPressure", currentPressure);
        data.setInteger("TargetTemp", targetTemperature);
        data.setInteger("CurrentTemp", currentTemperature);
        data.setInteger("Purity", purity);
        data.setInteger("ArgonBuffer", argonBuffer);
        data.setBoolean("PressurizingMode", pressurizingMode);
        data.setString("ActiveGas", activeGas.name());
        data.setBoolean("WasFullyDumped", wasFullyDumped);
        data.setBoolean("PurityGranted", purityGrantedThisCycle);
        return data;
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        if (data.hasKey("TargetPressure")) targetPressure = data.getInteger("TargetPressure");
        if (data.hasKey("CurrentPressure")) currentPressure = data.getInteger("CurrentPressure");
        if (data.hasKey("TargetTemp")) targetTemperature = data.getInteger("TargetTemp");
        if (data.hasKey("CurrentTemp")) currentTemperature = data.getInteger("CurrentTemp");
        if (data.hasKey("Purity")) purity = data.getInteger("Purity");
        if (data.hasKey("ArgonBuffer")) argonBuffer = data.getInteger("ArgonBuffer");
        if (data.hasKey("PressurizingMode")) pressurizingMode = data.getBoolean("PressurizingMode");
        if (data.hasKey("ActiveGas")) {
            try {
                activeGas = GasProfile.valueOf(data.getString("ActiveGas"));
            } catch (Exception ignored) {}
        }
        if (data.hasKey("WasFullyDumped")) wasFullyDumped = data.getBoolean("WasFullyDumped");
        if (data.hasKey("PurityGranted")) purityGrantedThisCycle = data.getBoolean("PurityGranted");
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, @NotNull List tooltip, boolean advanced) {
        super.addInformation(stack, world, tooltip, advanced);
        tooltip.add(I18n.format("gtvoidtech.machine.thermal_isostatic_furnace.tooltip.1"));
        tooltip.add(I18n.format("gtvoidtech.machine.thermal_isostatic_furnace.tooltip.2"));
    }

    @Override
    public void writeInitialSyncData(PacketBuffer buf) {
        super.writeInitialSyncData(buf);
        buf.writeInt(casingTier);
        buf.writeInt(coilTemperature);
        buf.writeInt(targetPressure);
        buf.writeInt(targetTemperature);
        buf.writeBoolean(this.hasGraphiteCoil);
    }

    @Override
    public void receiveInitialSyncData(PacketBuffer buf) {
        super.receiveInitialSyncData(buf);
        this.casingTier = buf.readInt();
        this.coilTemperature = buf.readInt();
        this.targetPressure = buf.readInt();
        this.targetTemperature = buf.readInt();
        this.hasGraphiteCoil = buf.readBoolean();
        if (getWorld() != null) {
            scheduleRenderUpdate();
        }
    }

    @Override
    public List<MultiblockShapeInfo> getMatchingShapes() {
        ArrayList<MultiblockShapeInfo> shapeInfo = new ArrayList<>();
        IBlockState[] casingTiers = GTVoidTechTraceabilityPredicate.getHIFPressureCasings();

        IBlockState graphiteCoil = VTMetaBlocks.VT_WIRE_COIL.getState(
                ricky.ceu.gtvoidtech.common.block.blocks.VTBlockWireCoil.CoilType.GRAPHITE_COIL);
        IBlockState molyCoil = GCYMMetaBlocks.UNIQUE_CASING.getState(
                BlockUniqueCasing.UniqueCasingType.MOLYBDENUM_DISILICIDE_COIL);

        IBlockState[] coils = {
                VTMetaBlocks.VT_WIRE_COIL.getState(VTBlockWireCoil.CoilType.GRAPHITE_COIL),
                WIRE_COIL.getState(BlockWireCoil.CoilType.RTM_ALLOY),
                WIRE_COIL.getState(BlockWireCoil.CoilType.HSS_G),
                WIRE_COIL.getState(BlockWireCoil.CoilType.NAQUADAH),
                WIRE_COIL.getState(BlockWireCoil.CoilType.TRINIUM),
                WIRE_COIL.getState(BlockWireCoil.CoilType.TRITANIUM)
        };

        for (int i = 0; i < casingTiers.length; i++) {
            IBlockState casing = casingTiers[i];
            IBlockState coil = coils[Math.min(i, coils.length - 1)];

            assert net.minecraft.init.Blocks.AIR != null;
            MultiblockShapeInfo.Builder builder = MultiblockShapeInfo.builder()
                    .aisle("CCCCC", "CGGGC", "CGGGC", "CGGGC", "CCCCC")
                    .aisle("CCCCC", "GKKKG", "G###G", "GKKKG", "CCCCC")
                    .aisle("CCCCC", "GKPKG", "G#H#G", "GKPKG", "CCCCC")
                    .aisle("CCCCC", "GKKKG", "G###G", "GKKKG", "CCCCC")
                    .aisle("EISOF", "CGGGC", "CGGGC", "CGGGC", "CMCCC")
                    .where('S', VTMetaTileEntities.HOT_ISOSTATIC_FURNACE, EnumFacing.SOUTH)
                    .where('C', casing)
                    .where('G', getGlassState())
                    .where('H', getHydraulicPressState())
                    .where('P', getPressPipeState())
                    .where('K', coil)
                    .where('#', net.minecraft.init.Blocks.AIR.getDefaultState())
                    .where('E', MetaTileEntities.ENERGY_INPUT_HATCH[GTValues.LV + Math.min(i, 4)], EnumFacing.SOUTH)
                    .where('I', MetaTileEntities.ITEM_IMPORT_BUS[GTValues.LV], EnumFacing.SOUTH)
                    .where('O', MetaTileEntities.ITEM_EXPORT_BUS[GTValues.LV], EnumFacing.SOUTH)
                    .where('F', MetaTileEntities.FLUID_IMPORT_HATCH[GTValues.LV], EnumFacing.SOUTH)
                    .where('M', MetaTileEntities.MAINTENANCE_HATCH, EnumFacing.SOUTH);

            shapeInfo.add(builder.build());
        }
        return shapeInfo;
    }
}
