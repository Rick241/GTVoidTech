package ricky.ceu.gtvoidtech.common.metatileentities.machines.annihilation;

import java.util.Collections;
import java.util.List;

import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.items.IItemHandlerModifiable;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.capability.IEnergyContainer;
import gregtech.api.capability.IMultipleTankHandler;
import gregtech.api.capability.impl.EnergyContainerList;
import gregtech.api.capability.impl.FluidTankList;
import gregtech.api.capability.impl.ItemHandlerList;
import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.ModularUI;
import gregtech.api.gui.widgets.AdvancedTextWidget;
import gregtech.api.gui.widgets.ClickButtonWidget;
import gregtech.api.gui.widgets.IndicatorImageWidget;
import gregtech.api.gui.widgets.ScrollableListWidget;
import gregtech.api.gui.widgets.ToggleButtonWidget;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.metatileentity.multiblock.MultiblockWithDisplayBase;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.PatternMatchContext;
import gregtech.api.util.GTTransferUtils;
import gregtech.api.util.TextFormattingUtil;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;
import gregtech.core.sound.GTSoundEvents;

import codechicken.lib.render.CCRenderState;
import codechicken.lib.render.pipeline.IVertexOperation;
import codechicken.lib.vec.Matrix4;
import ricky.ceu.gtvoidtech.api.render.VTTextures;

public class VTAnnihilationReactor extends MultiblockWithDisplayBase {

    private static final int SYNC_ANNIHILATION_STATE = 105;

    private final AnnihilationHandler handler;
    private IEnergyContainer energyContainers;
    private IMultipleTankHandler inputFluids;
    private IMultipleTankHandler outputFluids;
    private IItemHandlerModifiable outputItems;

    public VTAnnihilationReactor(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId);
        this.handler = new AnnihilationHandler(this);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new VTAnnihilationReactor(metaTileEntityId);
    }

    @Override
    protected void formStructure(PatternMatchContext context) {
        super.formStructure(context);
        this.energyContainers = new EnergyContainerList(getAbilities(MultiblockAbility.INPUT_ENERGY));
        this.inputFluids = new FluidTankList(true, getAbilities(MultiblockAbility.IMPORT_FLUIDS));
        this.outputFluids = new FluidTankList(false, getAbilities(MultiblockAbility.EXPORT_FLUIDS));
        this.outputItems = new ItemHandlerList(getAbilities(MultiblockAbility.EXPORT_ITEMS));
        handler.onStructureFormed();
        syncStateIfNeeded(true);
    }

    @Override
    public void invalidateStructure() {
        handler.onStructureInvalidated();
        this.energyContainers = null;
        this.inputFluids = null;
        this.outputFluids = null;
        this.outputItems = null;
        super.invalidateStructure();
        syncStateIfNeeded(true);
    }

    @Override
    protected void updateFormedValid() {
        if (energyContainers == null || inputFluids == null || outputFluids == null) return;
        handler.updateTick(energyContainers, inputFluids, outputFluids);
        syncStateIfNeeded(false);
    }

    void exportSlagItem(ItemStack slag) {
        if (outputItems != null && !slag.isEmpty()) {
            GTTransferUtils.addItemsToItemHandler(outputItems, false, Collections.singletonList(slag));
        }
    }

    // ---------------- GUI ----------------

    @Override
    protected ModularUI.Builder createUITemplate(EntityPlayer entityPlayer) {
        ModularUI.Builder builder = ModularUI.builder(GuiTextures.BACKGROUND, 210, 232);
        builder.image(4, 4, 202, 140, GuiTextures.DISPLAY);

        builder.widget(new IndicatorImageWidget(186, 124, 17, 17, getLogo())
                .setWarningStatus(getWarningLogo(), this::addWarningText)
                .setErrorStatus(getErrorLogo(), this::addErrorText));

        ScrollableListWidget textList = new ScrollableListWidget(8, 8, 174, 132);
        textList.addWidget(new AdvancedTextWidget(0, 0, this::addDisplayText, 0xFFFFFF).setMaxWidthLimit(172));
        builder.widget(textList);

        // Кнопка запуска / останова реактора
        builder.widget(new ToggleButtonWidget(185, 102, 18, 18,
                GuiTextures.BUTTON_POWER, handler::isReactorEnabled, val -> {
                    handler.setReactorEnabled(val);
                    syncStateIfNeeded(true);
                })
                        .setTooltipText("gtvoidtech.gui.annihilation.power.tooltip"));

        // Кнопка аварийного сброса плазмы и давления
        builder.widget(new ClickButtonWidget(185, 80, 18, 18, "!", clickData -> {
            handler.triggerEmergencyVent();
            syncStateIfNeeded(true);
        }).setTooltipText("gtvoidtech.gui.annihilation.vent.tooltip"));

        builder.bindPlayerInventory(entityPlayer.inventory, GuiTextures.SLOT, 24, 150);
        return builder;
    }

    @Override
    protected void addDisplayText(List<ITextComponent> textList) {
        super.addDisplayText(textList);
        if (!isStructureFormed()) return;

        AnnihilationHandler.ReactorPhase phase = handler.getPhase();
        TextFormatting phaseColor = phase == AnnihilationHandler.ReactorPhase.STEADY_STATE ? TextFormatting.GREEN :
                (phase == AnnihilationHandler.ReactorPhase.STARTUP ? TextFormatting.YELLOW :
                        (phase == AnnihilationHandler.ReactorPhase.EMERGENCY_VENT ? TextFormatting.GOLD :
                                TextFormatting.GRAY));

        textList.add(new TextComponentTranslation("gtvoidtech.gui.annihilation.phase",
                phaseColor + phase.name()));

        if (phase == AnnihilationHandler.ReactorPhase.STARTUP) {
            int pct = (handler.getStartupTicks() * 100) / AnnihilationHandler.STARTUP_DURATION_TICKS;
            textList.add(new TextComponentTranslation("gtvoidtech.gui.annihilation.startup_progress",
                    TextFormatting.AQUA + String.valueOf(pct) + "%"));
        }

        // Магнитное поле удержания
        double field = handler.getMagneticFieldPercent();
        TextFormatting fieldColor = field >= 95.0 ? TextFormatting.AQUA :
                (field >= 75.0 ? TextFormatting.YELLOW : TextFormatting.RED);
        textList.add(new TextComponentTranslation("gtvoidtech.gui.annihilation.magnetic_field",
                fieldColor + String.format("%.1f", field) + "%",
                TextFormatting.GRAY + TextFormattingUtil.formatNumbers(handler.getMagnetBufferEU() / 1_000_000L) +
                        "M EU"));

        // Температура бланкета
        int temp = handler.getBlanketTemp();
        TextFormatting tempColor = temp >= 4800 ? TextFormatting.RED :
                (temp >= 2800 ? TextFormatting.GOLD : TextFormatting.GREEN);
        textList.add(new TextComponentTranslation("gtvoidtech.gui.annihilation.blanket_temp",
                tempColor + String.valueOf(temp) + "K",
                TextFormatting.DARK_GRAY + String.valueOf(AnnihilationHandler.MELTDOWN_BLANKET_TEMP) + "K"));

        // Давление камеры и выход горячей плазмы
        textList.add(new TextComponentTranslation("gtvoidtech.gui.annihilation.pressure_plasma",
                TextFormatting.YELLOW + String.format("%.1f", handler.getChamberPressurePercent()) + "%",
                TextFormatting.LIGHT_PURPLE + String.valueOf(handler.getLastPlasmaRate()) + " mB/t"));

        // Гамма-нестабильность
        double instability = handler.getGammaInstability();
        if (instability > 0.0) {
            textList.add(new TextComponentTranslation("gtvoidtech.gui.annihilation.instability",
                    TextFormatting.DARK_RED + String.format("%.1f", instability) + "%")
                            .setStyle(new Style().setColor(TextFormatting.RED)));
        }
    }

    private boolean areSurroundingChunksLoaded(int radius) {
        World world = getWorld();
        if (world == null) return false;
        BlockPos pos = getPos();
        return world.isAreaLoaded(
                pos.add(-radius, -radius, -radius),
                pos.add(radius, radius, radius),
                false);
    }

    @Override
    public void checkStructurePattern() {
        if (!areSurroundingChunksLoaded(9)) {
            return;
        }
        super.checkStructurePattern();
    }

    // ---------------- Синхронизация и NBT ----------------

    private void syncStateIfNeeded(boolean force) {
        if (getWorld() == null || getWorld().isRemote) return;
        if (!force && !handler.needsSync()) return;
        writeCustomData(SYNC_ANNIHILATION_STATE, handler::writeSyncData);
        handler.markSynced();
    }

    @Override
    public void receiveCustomData(int dataId, PacketBuffer buf) {
        super.receiveCustomData(dataId, buf);
        if (dataId == SYNC_ANNIHILATION_STATE) {
            handler.readSyncData(buf);
            scheduleRenderUpdate();
        }
    }

    @Override
    public void writeInitialSyncData(PacketBuffer buf) {
        super.writeInitialSyncData(buf);
        handler.writeSyncData(buf);
    }

    @Override
    public void receiveInitialSyncData(PacketBuffer buf) {
        super.receiveInitialSyncData(buf);
        handler.readSyncData(buf);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);
        handler.writeToNBT(data);
        return data;
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        handler.readFromNBT(data);
    }

    // ---------------- Структура, звук и рендер ----------------
    @Override
    protected @NotNull BlockPattern createStructurePattern() {
        return AnnihilationStructure.create(selfPredicate());
    }

    @Override
    public boolean isActive() {
        return super.isActive() && handler.getPhase() == AnnihilationHandler.ReactorPhase.STEADY_STATE;
    }

    @Override
    public SoundEvent getSound() {
        return GTSoundEvents.ARC;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart sourcePart) {
        return VTTextures.VDA_CASING;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void renderMetaTileEntity(CCRenderState renderState, Matrix4 translation, IVertexOperation[] pipeline) {
        super.renderMetaTileEntity(renderState, translation, pipeline);
        Textures.FUSION_REACTOR_OVERLAY.renderOrientedState(renderState, translation, pipeline, getFrontFacing(),
                isActive(), handler.isReactorEnabled());
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, @NotNull List<String> tooltip,
                               boolean advanced) {
        super.addInformation(stack, world, tooltip, advanced);
        tooltip.add(I18n.format("gtvoidtech.machine.annihilation_reactor.tooltip.1"));
        tooltip.add(I18n.format("gtvoidtech.machine.annihilation_reactor.tooltip.2"));
        tooltip.add(I18n.format("gtvoidtech.machine.annihilation_reactor.tooltip.3"));
    }
}
