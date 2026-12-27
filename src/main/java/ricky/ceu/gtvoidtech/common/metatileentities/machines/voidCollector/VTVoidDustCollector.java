package ricky.ceu.gtvoidtech.common.metatileentities.machines.voidCollector;

import java.util.List;

import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import codechicken.lib.render.CCRenderState;
import codechicken.lib.render.pipeline.IVertexOperation;
import codechicken.lib.vec.Matrix4;

import gregtech.api.capability.GregtechDataCodes;
import gregtech.api.capability.IEnergyContainer;
import gregtech.api.capability.IMultipleTankHandler;
import gregtech.api.capability.impl.EnergyContainerList;
import gregtech.api.capability.impl.FluidTankList;
import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.ModularUI;
import gregtech.api.gui.widgets.AdvancedTextWidget;
import gregtech.api.gui.widgets.IndicatorImageWidget;
import gregtech.api.gui.widgets.ScrollableListWidget;
import gregtech.api.gui.widgets.ToggleButtonWidget;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.metatileentity.multiblock.MultiblockWithDisplayBase;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.MultiblockShapeInfo;
import gregtech.api.pattern.PatternMatchContext;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.core.sound.GTSoundEvents;

import ricky.ceu.gtvoidtech.api.render.VTTextures;
import ricky.ceu.gtvoidtech.common.metatileentities.hatch.MTEVoidFilterBlock;

public class VTVoidDustCollector extends MultiblockWithDisplayBase {

    private static final int SYNC_COLLECTOR_STATUS = 103;

    private final VoidCollectorHandler handler;
    private IMultipleTankHandler inputFluidInventory;
    private IMultipleTankHandler outputFluidInventory;
    private IEnergyContainer energyContainer;



    public VTVoidDustCollector(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId);
        this.handler = new VoidCollectorHandler(this);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new VTVoidDustCollector(metaTileEntityId);
    }

    @Override
    protected void formStructure(PatternMatchContext context) {
        super.formStructure(context);
        this.energyContainer = new EnergyContainerList(getAbilities(MultiblockAbility.INPUT_ENERGY));
        this.inputFluidInventory = new FluidTankList(true, getAbilities(MultiblockAbility.IMPORT_FLUIDS));
        this.outputFluidInventory = new FluidTankList(true, getAbilities(MultiblockAbility.EXPORT_FLUIDS));

        VoidCollectorStructure.orientFilters(getPos(), getFrontFacing(),
                getAbilities(MTEVoidFilterBlock.VOID_FILTER_ABILITY));

        handler.onStructureFormed(energyContainer, inputFluidInventory, outputFluidInventory);
        syncStatusIfNeeded(true);
    }


    @Override
    public void invalidateStructure() {
        super.invalidateStructure();
        this.energyContainer = null;
        this.inputFluidInventory = null;
        this.outputFluidInventory = null;
        handler.onStructureInvalidated();
        syncStatusIfNeeded(true);
    }

    @Override
    protected void updateFormedValid() {
        if (getWorld() == null || getWorld().isRemote) return;
/*
        if (getOffsetTimer() % 20 == 0) {
            this.energyContainer = new EnergyContainerList(getAbilities(MultiblockAbility.INPUT_ENERGY));
        }
*/
        handler.updateTick(energyContainer, inputFluidInventory, outputFluidInventory);
        syncStatusIfNeeded(false);
    }

    // ---------------- GUI ----------------

    @Override
    protected ModularUI.Builder createUITemplate(EntityPlayer entityPlayer) {
        ModularUI.Builder builder = ModularUI.builder(GuiTextures.BACKGROUND, 198, 224);
        builder.image(4, 4, 190, 136, GuiTextures.DISPLAY);

        builder.widget(new IndicatorImageWidget(174, 120, 17, 17, getLogo())
                .setWarningStatus(getWarningLogo(), this::addWarningText)
                .setErrorStatus(getErrorLogo(), this::addErrorText));

        ScrollableListWidget textList = new ScrollableListWidget(8, 8, 162, 128);
        textList.addWidget(new AdvancedTextWidget(0, 0, this::addDisplayText, 0xFFFFFF).setMaxWidthLimit(160));
        builder.widget(textList);

        builder.widget(new ToggleButtonWidget(173, 99, 18, 18,
                GuiTextures.BUTTON_POWER, handler::isWorkingEnabled, val -> {
            handler.setWorkingEnabled(val);
            syncStatusIfNeeded(true);
        }));

        builder.bindPlayerInventory(entityPlayer.inventory, GuiTextures.SLOT, 18, 144);
        return builder;
    }

    @Override
    protected void addDisplayText(List<ITextComponent> textList) {
        super.addDisplayText(textList);
        if (!isStructureFormed()) return;

        int percent = (int) ((handler.getProgressTicks() * 100L) / VoidCollectorHandler.CYCLE_DURATION);
        textList.add(new TextComponentTranslation("gtvoidtech.gui.void_collector.progress",
                TextFormatting.AQUA + String.valueOf(percent),
                TextFormatting.AQUA + String.valueOf(handler.getProgressTicks() / 20))
                .setStyle(new Style().setColor(TextFormatting.GRAY)));

        textList.add(new TextComponentTranslation(handler.isVoidRiftOpen()
                ? "gtvoidtech.gui.void_collector.rift_open"
                : "gtvoidtech.gui.void_collector.rift_blocked")
                .setStyle(new Style().setColor(handler.isVoidRiftOpen() ? TextFormatting.DARK_PURPLE : TextFormatting.RED)));

        textList.add(new TextComponentTranslation(handler.areFiltersValid()
                ? "gtvoidtech.gui.void_collector.filter_ok"
                : "gtvoidtech.gui.void_collector.filter_missing")
                .setStyle(new Style().setColor(handler.areFiltersValid() ? TextFormatting.GREEN : TextFormatting.RED)));

        if (!handler.hasGel()) {
            textList.add(new TextComponentTranslation("gtvoidtech.gui.void_collector.no_gel")
                    .setStyle(new Style().setColor(TextFormatting.YELLOW)));
        }
        if (!handler.canOutput()) {
            textList.add(new TextComponentTranslation("gtvoidtech.gui.void_collector.buffer_full")
                    .setStyle(new Style().setColor(TextFormatting.YELLOW)));
        }
    }

    @Override
    protected void addWarningText(List<ITextComponent> textList) {
        super.addWarningText(textList);
        if (!isStructureFormed()) return;

        if (!handler.hasEnergy()) {
            textList.add(new TextComponentTranslation("gtvoidtech.gui.void_collector.no_energy")
                    .setStyle(new Style().setColor(TextFormatting.YELLOW)));
        }
        if (!handler.hasGel()) {
            textList.add(new TextComponentTranslation("gtvoidtech.gui.void_collector.no_gel")
                    .setStyle(new Style().setColor(TextFormatting.YELLOW)));
        }
        if (!handler.canOutput()) {
            textList.add(new TextComponentTranslation("gtvoidtech.gui.void_collector.buffer_full")
                    .setStyle(new Style().setColor(TextFormatting.YELLOW)));
        }
    }

    // ---------------- Синхронизация и NBT ----------------

    private void syncStatusIfNeeded(boolean force) {
        if (getWorld() == null || getWorld().isRemote) return;
        if (!force && !handler.needsStatusSync()) return;
        writeCustomData(SYNC_COLLECTOR_STATUS, handler::writeSyncData);
        handler.markStatusSynced();
    }

    @Override
    public void receiveCustomData(int dataId, PacketBuffer buf) {
        super.receiveCustomData(dataId, buf);
        if (dataId == GregtechDataCodes.WORKABLE_ACTIVE) {
            handler.setActiveClient(buf.readBoolean());
            scheduleRenderUpdate();
        } else if (dataId == SYNC_COLLECTOR_STATUS) {
            handler.readSyncData(buf);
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
        return VoidCollectorStructure.create(selfPredicate());
    }

    @Override
    public List<MultiblockShapeInfo> getMatchingShapes() {
        return VoidCollectorStructure.buildMatchingShapes();
    }

    @Override
    public SoundEvent getSound() {
        return GTSoundEvents.COOLING;
    }

    @Override
    public boolean isActive() {
        return super.isActive() && handler.isActive();
    }

    @SideOnly(Side.CLIENT)
    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart sourcePart) {
        return VTTextures.VOID_DUST_COLLECTOR_CASING;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void renderMetaTileEntity(CCRenderState renderState, Matrix4 translation, IVertexOperation[] pipeline) {
        super.renderMetaTileEntity(renderState, translation, pipeline);
        this.getFrontOverlay().renderOrientedState(renderState, translation, pipeline,
                getFrontFacing(), isActive(), handler.isWorkingEnabled());
    }

    @SideOnly(Side.CLIENT)
    @NotNull
    @Override
    protected ICubeRenderer getFrontOverlay() {
        return VTTextures.VOID_DUST_COLLECTOR_OVERLAY;
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, @NotNull List tooltip, boolean advanced) {
        super.addInformation(stack, world, tooltip, advanced);
        tooltip.add(I18n.format("gtvoidtech.machine.void_dust_collector.tooltip.1"));
        tooltip.add(I18n.format("gtvoidtech.machine.void_dust_collector.tooltip.2"));
    }
}