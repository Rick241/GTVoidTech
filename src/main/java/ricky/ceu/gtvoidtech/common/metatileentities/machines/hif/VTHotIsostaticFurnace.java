package ricky.ceu.gtvoidtech.common.metatileentities.machines.hif;

import static gregtech.api.GTValues.*;
import static ricky.ceu.gtvoidtech.api.util.VTDataCodes.SYNC_CASING_TIER;

import java.util.List;

import gregtech.api.GTValues;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.block.IHeatingCoilBlockStats;
import gregtech.api.capability.IHeatingCoil;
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
import gregtech.api.pattern.MultiblockShapeInfo;
import gregtech.api.pattern.PatternMatchContext;
import gregtech.api.recipes.Recipe;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;
import gregtech.client.renderer.texture.cube.OrientedOverlayRenderer;

import ricky.ceu.gtvoidtech.api.metatileentity.VTMultiblockController;
import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.api.recipes.recipeproperties.HIF_PressureDeviationProperty;
import ricky.ceu.gtvoidtech.api.recipes.recipeproperties.HIF_PressureProperty;
import ricky.ceu.gtvoidtech.api.recipes.recipeproperties.HIF_QualityProperty;
import ricky.ceu.gtvoidtech.api.recipes.recipeproperties.HIF_TemperatureProperty;
import ricky.ceu.gtvoidtech.api.render.VTTextures;
import ricky.ceu.gtvoidtech.api.util.GTVoidTechTraceabilityPredicate;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockWireCoil;

public class VTHotIsostaticFurnace extends VTMultiblockController implements IHeatingCoil {

    private static final int SYNC_CHAMBER_DATA = 102;

    private final HIFChamberHandler chamber;

    public VTHotIsostaticFurnace(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId, VTRecipeMaps.HOT_ISOSTATIC_FURNACE);
        this.chamber = new HIFChamberHandler(this);
        this.recipeMapWorkable = new HIFRecipeLogic(this);
    }

    public HIFChamberHandler getChamber() {
        return chamber;
    }

    @Override
    public int getCurrentTemperature() {
        return chamber.getCurrentTemperature();
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new VTHotIsostaticFurnace(metaTileEntityId);
    }

    // ---------------- Жизненный цикл и тики ----------------
    @Override
    protected void formStructure(PatternMatchContext context) {
        super.formStructure(context);
        int tier = context.getOrDefault(GTVoidTechTraceabilityPredicate.HIF_CASING_TIER_KEY, 0);
        Object coilType = context.get("CoilType");

        // Определяем температуру катушки
        int coilTemp;
        boolean isGraphite = false;
        if (coilType instanceof IHeatingCoilBlockStats) {
            coilTemp = ((IHeatingCoilBlockStats) coilType).getCoilTemperature();
            // Проверяем, является ли катушка графитовой (для бонуса к чистоте)
            isGraphite = (coilTemp == HIFChamberHandler.GRAPHITE_COIL_TEMP);
        } else {
            coilTemp = HIFChamberHandler.GRAPHITE_COIL_TEMP;
        }

        chamber.onStructureFormed(tier, coilTemp, isGraphite);

        if (getWorld() != null && !getWorld().isRemote && getOffsetTimer() > 0) {
            writeCustomData(SYNC_CASING_TIER, buf -> {
                buf.writeInt(chamber.getCasingTier());
                buf.writeInt(chamber.getCoilTemperature());
            });
            syncChamberIfNeeded(true);
        }
    }

    @Override
    public boolean isActive() {
        return super.isActive() || (isStructureFormed() &&
                chamber.getCurrentTemperature() > HIFChamberHandler.AMBIENT_TEMP &&
                chamber.hasHeatingEnergy());
    }



    @Override
    public void invalidateStructure() {
        super.invalidateStructure();
        chamber.onStructureInvalidated();
        // ✅ Форс-синк: клиент узнаёт о разборке сразу
        syncChamberIfNeeded(true);
    }

    @Override
    public void update() {
        super.update();
        if (getWorld() == null || getWorld().isRemote || !isStructureFormed()) return;
        chamber.updateTick();
        syncChamberIfNeeded(false);
    }

    // ---------------- Вспомогательные методы для HIFChamberHandler ----------------
    boolean consumeChamberEnergy(long amount) {
        if (energyContainer == null || energyContainer.getEnergyStored() < amount) return false;
        energyContainer.changeEnergy(-amount);
        return true;
    }

    long getHatchVoltage() {
        if (energyContainer == null) return 0;
        long voltage = energyContainer.getInputVoltage();
        return voltage > 0 ? voltage : 0;
    }


    // ✅ Убран sendChatStatus — сообщения в чат не нужны

    public void togglePressurizingMode() {
        if (getWorld() == null || getWorld().isRemote) return;
        if (!isStructureFormed()) {
            // ✅ Больше не спамим в чат
            return;
        }
        chamber.togglePressurizingMode();
        syncChamberIfNeeded(true);
    }

    // ✅ Публичные геттеры для инвентарей (нужны HIFChamberHandler)
    public IMultipleTankHandler getInputFluidInventory() {
        return inputFluidInventory;
    }

    public IMultipleTankHandler getOutputFluidInventory() {
        return outputFluidInventory;
    }

    // ---------------- Проверка рецептов ----------------
    @Override
    public boolean checkRecipe(@NotNull Recipe recipe, boolean consumeIfSuccess) {
        int requiredQuality = recipe.hasProperty(HIF_QualityProperty.getInstance()) ?
                recipe.getProperty(HIF_QualityProperty.getInstance(), 80) : chamber.getMaxPurity();
        if (chamber.getPurity() < requiredQuality) return false;
        if (recipe.hasProperty(HIF_TemperatureProperty.getInstance())) {
            int requiredTemp = recipe.getProperty(HIF_TemperatureProperty.getInstance(),
                    HIFChamberHandler.AMBIENT_TEMP);
            if (Math.abs(chamber.getCurrentTemperature() - requiredTemp) > 25) return false;
        }
        if (recipe.hasProperty(HIF_PressureProperty.getInstance())) {
            int reqP = recipe.getProperty(HIF_PressureProperty.getInstance(), 5);
            boolean allowDev = Boolean.TRUE
                    .equals(recipe.getProperty(HIF_PressureDeviationProperty.getInstance(), false));
            double diffRatio = Math.abs(chamber.getCurrentPressure() - reqP) / (double) Math.max(1, reqP);
            if (!allowDev && diffRatio > 0.02) return false;
            if (allowDev && diffRatio > 0.30) return false;
        }
        return super.checkRecipe(recipe, consumeIfSuccess);
    }

    // ---------------- GUI и локализованный дисплей ----------------
    @Override
    protected ModularUI.Builder createUITemplate(EntityPlayer entityPlayer) {
        int width = 216;
        int height = 250;
        ModularUI.Builder builder = ModularUI.builder(GuiTextures.BACKGROUND, width, height);
        builder.image(4, 4, width - 8, 105, GuiTextures.DISPLAY);
        builder.widget(new IndicatorImageWidget(width - 24, 89, 17, 17, getLogo())
                .setWarningStatus(getWarningLogo(), this::addWarningText)
                .setErrorStatus(getErrorLogo(), this::addErrorText));
        ScrollableListWidget scrollList = new ScrollableListWidget(8, 8, width - 32, 97);
        scrollList.addWidget(new AdvancedTextWidget(0, 0, this::addDisplayText, 0xFFFFFF)
                .setMaxWidthLimit(width - 36)
                .setClickHandler(this::handleDisplayClick));
        builder.widget(scrollList);
        builder.widget(new ToggleButtonWidget(width - 25, 68, 18, 18,
                GuiTextures.BUTTON_POWER, this.recipeMapWorkable::isWorkingEnabled,
                this.recipeMapWorkable::setWorkingEnabled));
        builder.widget(new ToggleButtonWidget(width - 25, 46, 18, 18,
                VTTextures.PRESSURE_MODE,
                chamber::isPressurizingMode,
                pressed -> togglePressurizingMode())
                .setTooltipText("gtvoidtech.gui.hif.pressurize.tooltip"));
        builder.widget(new SliderWidget("gtvoidtech.gui.hif.slider.pressure", 8, 113, width - 16, 18,
                5.0f, (float) Math.max(5, chamber.getMaxPressure()), (float) chamber.getTargetPressure(),
                val -> chamber.setTargetPressure(Math.round(val))));

        // Слайдер температуры: максимум = температура катушки (или 300K если структура не сформирована)
        int maxTemp = Math.max(HIFChamberHandler.AMBIENT_TEMP, chamber.getCoilTemperature());
        builder.widget(new SliderWidget("gtvoidtech.gui.hif.slider.temp", 8, 134, width - 16, 18,
                (float) HIFChamberHandler.AMBIENT_TEMP,
                (float) maxTemp,
                (float) chamber.getTargetTemperature(),
                val -> chamber.setTargetTemperature(Math.round(val))));

        builder.bindPlayerInventory(entityPlayer.inventory, GuiTextures.SLOT, 27, 166);
        return builder;
    }

    @Override
    public void addDisplayText(List<ITextComponent> textList) {
        super.addDisplayText(textList);
        if (!isStructureFormed()) return;
        textList.add(new TextComponentTranslation("gtvoidtech.gui.hif.status.pressure",
                TextFormatting.AQUA + String.valueOf(chamber.getCurrentPressure()),
                TextFormatting.AQUA + String.valueOf(chamber.getTargetPressure()),
                TextFormatting.DARK_GRAY + String.valueOf(chamber.getMaxPressure())));
        textList.add(new TextComponentTranslation("gtvoidtech.gui.hif.status.temp",
                TextFormatting.GOLD + String.valueOf(chamber.getCurrentTemperature()),
                TextFormatting.GOLD + String.valueOf(chamber.getTargetTemperature()),
                TextFormatting.DARK_GRAY + String.valueOf(chamber.getCoilTemperature())));
        int maxP = chamber.getMaxPurity();
        TextFormatting pColor = (maxP > 0 && chamber.getPurity() >= maxP) ? TextFormatting.GREEN :
                TextFormatting.YELLOW;
        textList.add(new TextComponentTranslation("gtvoidtech.gui.hif.status.purity_gas",
                pColor + String.valueOf(chamber.getPurity()),
                pColor + String.valueOf(maxP),
                TextFormatting.AQUA + chamber.getActiveGas().displayName));
    }

    // ---------------- Синхронизация и NBT ----------------
    private void syncChamberIfNeeded(boolean force) {
        if (getWorld() == null || getWorld().isRemote) return;
        if (!force && !chamber.needsSync()) return;
        writeCustomData(SYNC_CHAMBER_DATA, chamber::writeSyncData);
        chamber.markSynced();
    }

    @Override
    public void receiveCustomData(int dataId, PacketBuffer buf) {
        super.receiveCustomData(dataId, buf);
        if (dataId == SYNC_CASING_TIER) {
            int tier = buf.readInt();
            int temp = buf.readInt();
            chamber.onStructureFormed(tier, temp,
                    chamber.getCoilTemperature() == HIFChamberHandler.GRAPHITE_COIL_TEMP);
            scheduleRenderUpdate();
        } else if (dataId == SYNC_CHAMBER_DATA) {
            boolean prevActive = isActive();
            chamber.readSyncData(buf);
            if (prevActive != isActive() && getWorld() != null) {
                scheduleRenderUpdate();
            }
        }

    }

    @Override
    public void writeInitialSyncData(PacketBuffer buf) {
        super.writeInitialSyncData(buf);
        chamber.writeSyncData(buf);
    }

    @Override
    public void receiveInitialSyncData(PacketBuffer buf) {
        super.receiveInitialSyncData(buf);
        chamber.readSyncData(buf);
        if (getWorld() != null) scheduleRenderUpdate();
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);
        chamber.writeToNBT(data);
        return data;
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        chamber.readFromNBT(data);
    }

    // ---------------- Рендер, структура и тултипы ----------------
    @Override
    protected @NotNull BlockPattern createStructurePattern() {
        return HIFStructure.create(this, selfPredicate());
    }

    @Override
    public List<MultiblockShapeInfo> getMatchingShapes() {
        return HIFStructure.buildMatchingShapes();
    }

    @SideOnly(Side.CLIENT)
    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart sourcePart) {
        switch (chamber.getCasingTier()) {
            case 1:
                return VTTextures.HIF_CASING_2;
            case 2:
                return VTTextures.HIF_CASING_3;
            case 3:
                return VTTextures.HIF_CASING_4;
            case 4:
                return VTTextures.HIF_CASING_5;
            default:
                return VTTextures.HIF_CASING_1;
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    protected @NotNull OrientedOverlayRenderer getFrontOverlay() {
        return Textures.ELECTRIC_FURNACE_OVERLAY;
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, @NotNull List<String> tooltip,
                               boolean advanced) {
        super.addInformation(stack, world, tooltip, advanced);
        tooltip.add(I18n.format("gtvoidtech.machine.thermal_isostatic_furnace.tooltip.1"));
        tooltip.add(I18n.format("gtvoidtech.machine.thermal_isostatic_furnace.tooltip.2"));
    }
}
