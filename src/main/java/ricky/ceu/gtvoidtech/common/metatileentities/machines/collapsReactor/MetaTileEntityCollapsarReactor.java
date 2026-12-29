package ricky.ceu.gtvoidtech.common.metatileentities.machines.collapsReactor;

import java.util.List;

import javax.annotation.Nonnull;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import gregtech.api.GTValues;
import gregtech.api.capability.IEnergyContainer;
import gregtech.api.capability.IMultipleTankHandler;
import gregtech.api.capability.impl.EnergyContainerList;
import gregtech.api.capability.impl.FluidTankList;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.metatileentity.multiblock.MultiblockWithDisplayBase;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.PatternMatchContext;
import gregtech.api.util.TextFormattingUtil;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;

import codechicken.lib.render.CCRenderState;
import codechicken.lib.render.pipeline.IVertexOperation;
import codechicken.lib.vec.Matrix4;

public class MetaTileEntityCollapsarReactor extends MultiblockWithDisplayBase {

    private static final int SYNC_COLLAPSAR_STATE = 104;

    /**
     * Guard загрузки чанков должен покрывать ВСЮ сферу:
     * центр в RADIUS перед контроллером + радиус RADIUS + запас = 32.
     * Иначе ре-чек структуры на выгруженном дальнем чанке увидит «воздух»
     * и машина сама себя инвалидирует.
     */
    private static final int STRUCTURE_EXTENT = CollapsarHandler.RADIUS * 2 + 2; // 32, покрывает всю сферу

    private final CollapsarHandler handler;
    private EnergyContainerList inputEnergyContainers;
    private IMultipleTankHandler inputFluidInventory;
    private IMultipleTankHandler outputFluidInventory;
    private boolean hasUIVHatch = false;

    public MetaTileEntityCollapsarReactor(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId);
        this.handler = new CollapsarHandler(this);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new MetaTileEntityCollapsarReactor(metaTileEntityId);
    }

    @Override
    public boolean hasMaintenanceMechanics() {
        return false;
    }

    @Override
    protected void replaceVariantBlocksActive(boolean isActive) {
        // Не включаем белую Bloom-текстуру на обшивке
    }

    protected void initializeAbilities() {
        List<IEnergyContainer> energyHatches = getAbilities(MultiblockAbility.INPUT_ENERGY);
        this.inputEnergyContainers = new EnergyContainerList(energyHatches);
        this.inputFluidInventory = new FluidTankList(true, getAbilities(MultiblockAbility.IMPORT_FLUIDS));
        this.outputFluidInventory = new FluidTankList(false, getAbilities(MultiblockAbility.EXPORT_FLUIDS));

        this.hasUIVHatch = false;
        for (IEnergyContainer container : energyHatches) {
            if (container.getInputVoltage() >= GTValues.V[GTValues.UIV]) {
                this.hasUIVHatch = true;
                break;
            }
        }
    }

    @Override
    protected void formStructure(PatternMatchContext context) {
        super.formStructure(context);
        initializeAbilities();
        handler.onStructureFormed();
        syncStateIfNeeded(true);
    }

    @Override
    public void invalidateStructure() {
        handler.onStructureInvalidated();
        super.invalidateStructure();
    }

    @Override
    public void onRemoval() {
        handler.removeCenterBlock();
        super.onRemoval();
    }

    @SideOnly(Side.CLIENT)
    private boolean isClientGamePaused() {
        return Minecraft.getMinecraft().isGamePaused();
    }

    private boolean isServerPaused() {
        if (FMLCommonHandler.instance().getSide().isClient()) {
            return isClientGamePaused();
        }
        return false;
    }

    @Override
    protected void updateFormedValid() {
        if (getWorld() == null || getWorld().isRemote) return;
        if (isServerPaused()) return;
        if (inputEnergyContainers == null || inputFluidInventory == null || outputFluidInventory == null) {
            initializeAbilities();
        }
        handler.updateTick(inputEnergyContainers, inputFluidInventory, outputFluidInventory, hasUIVHatch);
        syncStateIfNeeded(false);
    }

    // ---------------- Синхронизация и NBT ----------------
    private void syncStateIfNeeded(boolean force) {
        if (getWorld() == null || getWorld().isRemote) return;
        if (!force && !handler.needsSync()) return;
        writeCustomData(SYNC_COLLAPSAR_STATE, handler::writeSyncData);
        handler.markSynced();
    }

    @Override
    public void receiveCustomData(int dataId, PacketBuffer buf) {
        super.receiveCustomData(dataId, buf);
        if (dataId == SYNC_COLLAPSAR_STATE) {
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
        if (!areSurroundingChunksLoaded(STRUCTURE_EXTENT)) return;
        super.checkStructurePattern();
    }

    // ---------------- GUI ----------------
    @Override
    protected void addDisplayText(List<ITextComponent> textList) {
        super.addDisplayText(textList);
        if (!isStructureFormed()) return;

        double chargePercent = (handler.getShieldEnergyStored() / (double) CollapsarHandler.MAX_SHIELD_ENERGY) * 100.0;
        TextFormatting chargeColor = handler.isShieldFullyCharged() ? TextFormatting.GREEN : TextFormatting.YELLOW;
        textList.add(new TextComponentTranslation("gtvoidtech.multiblock.collapsar.shield_buffer",
                TextFormattingUtil.formatNumbers(handler.getShieldEnergyStored()),
                TextFormattingUtil.formatNumbers(CollapsarHandler.MAX_SHIELD_ENERGY),
                String.format("%.1f", chargePercent) + "%")
                        .setStyle(new Style().setColor(chargeColor)));

        if (handler.getMassPercent() >= CollapsarHandler.SHIELD_FAILURE_MASS) {
            textList.add(new TextComponentTranslation("gtvoidtech.multiblock.collapsar.shield_broken")
                    .setStyle(new Style().setColor(TextFormatting.DARK_RED)));
        } else {
            TextFormatting shieldColor = handler.isShieldActive() ? TextFormatting.GREEN : TextFormatting.RED;
            String shieldKey = handler.isShieldActive() ? "gtvoidtech.multiblock.collapsar.shield_on" :
                    "gtvoidtech.multiblock.collapsar.shield_off";
            textList.add(new TextComponentTranslation(shieldKey,
                    TextFormattingUtil.formatNumbers(handler.getCurrentShieldDrain()))
                            .setStyle(new Style().setColor(shieldColor)));
        }

        if (!handler.isShieldFullyCharged()) {
            textList.add(new TextComponentTranslation("gtvoidtech.multiblock.collapsar.fuel_locked")
                    .setStyle(new Style().setColor(TextFormatting.GOLD)));
        }

        TextFormatting massColor = handler.isBlackHoleSpawned() ? TextFormatting.AQUA : TextFormatting.YELLOW;
        textList.add(new TextComponentTranslation("gtvoidtech.multiblock.collapsar.mass_percent",
                String.format("%.2f", handler.getMassPercent()) + "%")
                        .setStyle(new Style().setColor(massColor)));

        if (handler.isBlackHoleSpawned()) {
            double load = handler.getShieldLoadPercent();
            TextFormatting loadColor = load >= 98.0 ? TextFormatting.DARK_RED :
                    (load >= 75.0 ? TextFormatting.GOLD : TextFormatting.GREEN);
            textList.add(new TextComponentTranslation("gtvoidtech.multiblock.collapsar.shield_load",
                    String.format("%.1f", load) + "%")
                            .setStyle(new Style().setColor(loadColor)));
        }

        textList.add(new TextComponentTranslation("gtvoidtech.multiblock.collapsar.critical_red",
                String.format("%.1f", handler.getCriticalOverload()) + "%")
                        .setStyle(new Style().setColor(TextFormatting.RED)));
    }

    // ---------------- Структура и рендер ----------------
    @Nonnull
    @Override
    protected BlockPattern createStructurePattern() {
        return CollapsarStructure.create(selfPredicate(), CollapsarHandler.RADIUS);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart sourcePart) {
        return Textures.FUSION_TEXTURE;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void renderMetaTileEntity(CCRenderState renderState, Matrix4 translation, IVertexOperation[] pipeline) {
        super.renderMetaTileEntity(renderState, translation, pipeline);
        Textures.MULTIBLOCK_WORKABLE_OVERLAY.renderOrientedState(renderState, translation, pipeline, getFrontFacing(),
                handler.isBeamsActive() || handler.isBlackHoleSpawned(), handler.isBeamsActive());
    }
}
