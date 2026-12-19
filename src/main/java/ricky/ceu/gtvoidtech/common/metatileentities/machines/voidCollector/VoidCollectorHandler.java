package ricky.ceu.gtvoidtech.common.metatileentities.machines.voidCollector;

import static gregtech.api.GTValues.UV;

import java.util.List;

import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;

import gregtech.api.GTValues;
import gregtech.api.capability.GregtechDataCodes;
import gregtech.api.capability.IEnergyContainer;
import gregtech.api.capability.IMultipleTankHandler;

import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTActiveBlockCasing;
import ricky.ceu.gtvoidtech.common.metatileentities.hatch.MTEVoidFilterBlock;
import ricky.ceu.gtvoidtech.common.metatileentities.hatch.MTEVoidRiftScanner;

public class VoidCollectorHandler {

    public static final int GEL_PER_CYCLE = 1000;
    public static final int CYCLE_DURATION = 1200;
    public static final long EU_PER_TICK = GTValues.VA[UV];

    private final VTVoidDustCollector controller;

    private int progressTicks = 0;
    private boolean isActive = false;
    private boolean workingEnabled = true;
    private boolean voidRiftOpen = false;
    private boolean filtersValid = false;

    // Для diff-синхронизации прогресса в GUI
    private int lastSyncedSeconds = -1;
    private boolean lastSyncedRift = false;
    private boolean lastSyncedFilters = false;

    public VoidCollectorHandler(VTVoidDustCollector controller) {
        this.controller = controller;
    }

    public int getProgressTicks() { return progressTicks; }
    public boolean isActive() { return isActive; }
    public boolean isWorkingEnabled() { return workingEnabled; }
    public boolean isVoidRiftOpen() { return voidRiftOpen; }
    public boolean areFiltersValid() { return filtersValid; }

    public void setWorkingEnabled(boolean enabled) {
        this.workingEnabled = enabled;
        controller.markDirty();
    }

    public void onStructureFormed() {
        refreshScannerAndFilters();
    }

    public void onStructureInvalidated() {
        this.isActive = false;
        this.progressTicks = 0;
        this.voidRiftOpen = false;
        this.filtersValid = false;
    }

    public void refreshScannerAndFilters() {
        List<MTEVoidRiftScanner> scanners = controller.getAbilities(MTEVoidRiftScanner.VOID_RIFT_SCANNER_ABILITY);
        this.voidRiftOpen = !scanners.isEmpty() && scanners.get(0).scanBelow();

        List<MTEVoidFilterBlock> filters = controller.getAbilities(MTEVoidFilterBlock.VOID_FILTER_ABILITY);
        boolean valid = (filters.size() == 6);
        if (valid) {
            for (MTEVoidFilterBlock filter : filters) {
                if (!filter.hasValidFilter()) {
                    valid = false;
                    break;
                }
            }
        }
        this.filtersValid = valid;
    }

    public void updateTick(IEnergyContainer energyContainer, IMultipleTankHandler inputs, IMultipleTankHandler outputs) {
        if (controller.getOffsetTimer() % 20 == 0) {
            refreshScannerAndFilters();
        }

        boolean canWork = workingEnabled && voidRiftOpen && filtersValid
                && hasInputGel(inputs) && canFitOutput(outputs) && hasEnoughEnergy(energyContainer);

        if (!canWork) {
            setActive(false);
            return;
        }

        long consumed = energyContainer.changeEnergy(-EU_PER_TICK);
        if (consumed == 0) {
            setActive(false);
            return;
        }

        setActive(true);

        progressTicks++;
        if (progressTicks >= CYCLE_DURATION) {
            progressTicks = 0;
            completeCycle(inputs, outputs);
        }
    }

    private void completeCycle(IMultipleTankHandler inputs, IMultipleTankHandler outputs) {
        if (inputs == null || outputs == null) return;
        FluidStack req = VTMaterials.void_capture_gel.getFluid(GEL_PER_CYCLE);
        FluidStack drained = inputs.drain(req, true);
        if (drained != null && drained.amount >= GEL_PER_CYCLE) {
            outputs.fill(VTMaterials.void_saturated_gel.getFluid(GEL_PER_CYCLE), true);
            for (MTEVoidFilterBlock filterBlock : controller.getAbilities(MTEVoidFilterBlock.VOID_FILTER_ABILITY)) {
                filterBlock.damageFilter(1);
            }
            refreshScannerAndFilters();
        }
        controller.markDirty();
    }

    public boolean hasInputGel(IMultipleTankHandler inputs) {
        if (inputs == null) return false;
        FluidStack req = VTMaterials.void_capture_gel.getFluid(GEL_PER_CYCLE);
        FluidStack drained = inputs.drain(req, false);
        return drained != null && drained.amount >= GEL_PER_CYCLE;
    }

    public boolean canFitOutput(IMultipleTankHandler outputs) {
        if (outputs == null) return false;
        FluidStack out = VTMaterials.void_saturated_gel.getFluid(GEL_PER_CYCLE);
        return outputs.fill(out, false) == GEL_PER_CYCLE;
    }

    public boolean hasEnoughEnergy(IEnergyContainer energyContainer) {
        return energyContainer != null && energyContainer.getEnergyStored() >= EU_PER_TICK;
    }

    private void setActive(boolean active) {
        if (this.isActive != active) {
            this.isActive = active;
            setVentsActive(active);
            controller.markDirty();

            World world = controller.getWorld();
            if (world != null && !world.isRemote) {
                controller.writeCustomData(GregtechDataCodes.WORKABLE_ACTIVE, buf -> buf.writeBoolean(active));
                controller.scheduleRenderUpdate();
            }
        }
    }

    private void setVentsActive(boolean active) {
        World world = controller.getWorld();
        if (world == null || world.isRemote || !controller.isStructureFormed()) return;

        IBlockState fromState = getVentCasingState(!active);
        IBlockState toState = getVentCasingState(active);

        BlockPos controllerPos = controller.getPos();
        for (BlockPos checkPos : BlockPos.getAllInBoxMutable(
                controllerPos.add(-8, -1, -8),
                controllerPos.add(8, 10, 8))) {
            if (world.getBlockState(checkPos).equals(fromState)) {
                world.setBlockState(checkPos, toState, 2);
            }
        }
    }

    public static IBlockState getVentCasingState(boolean active) {
        return VTMetaBlocks.ACTIVE_BLOCK_CASING.getState(
                active ? VTActiveBlockCasing.CasingType.VENT_CASING_ACTIVE
                        : VTActiveBlockCasing.CasingType.VENT_CASING);
    }

    // ---------------- Синхронизация и NBT ----------------

    public boolean needsStatusSync() {
        int currentSec = progressTicks / 20;
        return currentSec != lastSyncedSeconds
                || voidRiftOpen != lastSyncedRift
                || filtersValid != lastSyncedFilters;
    }

    public void markStatusSynced() {
        lastSyncedSeconds = progressTicks / 20;
        lastSyncedRift = voidRiftOpen;
        lastSyncedFilters = filtersValid;
    }

    public void writeSyncData(PacketBuffer buf) {
        buf.writeVarInt(progressTicks);
        buf.writeBoolean(isActive);
        buf.writeBoolean(workingEnabled);
        buf.writeBoolean(voidRiftOpen);
        buf.writeBoolean(filtersValid);
    }

    public void readSyncData(PacketBuffer buf) {
        this.progressTicks = buf.readVarInt();
        this.isActive = buf.readBoolean();
        this.workingEnabled = buf.readBoolean();
        this.voidRiftOpen = buf.readBoolean();
        this.filtersValid = buf.readBoolean();
    }

    public void setActiveClient(boolean active) {
        this.isActive = active;
    }

    public void writeToNBT(NBTTagCompound data) {
        data.setInteger("ProgressTicks", progressTicks);
        data.setBoolean("IsActive", isActive);
        data.setBoolean("WorkingEnabled", workingEnabled);
    }

    public void readFromNBT(NBTTagCompound data) {
        if (data.hasKey("ProgressTicks")) progressTicks = data.getInteger("ProgressTicks");
        if (data.hasKey("IsActive")) isActive = data.getBoolean("IsActive");
        if (data.hasKey("WorkingEnabled")) workingEnabled = data.getBoolean("WorkingEnabled");
    }
}
