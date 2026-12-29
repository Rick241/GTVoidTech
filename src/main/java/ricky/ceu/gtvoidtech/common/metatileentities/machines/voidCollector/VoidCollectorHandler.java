package ricky.ceu.gtvoidtech.common.metatileentities.machines.voidCollector;

import static gregtech.api.GTValues.UV;

import java.util.ArrayList;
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
    public static final int REQUIRED_FILTERS = 6;
    private static final int RIFT_SCAN_INTERVAL = 20;

    private final VTVoidDustCollector controller;

    // ---------------- состояние ----------------
    private int progressTicks = 0;
    private boolean isActive = false;
    private boolean workingEnabled = true;
    private boolean voidRiftOpen = false;
    private boolean filtersValid = false;

    // Считаются на сервере и синхронизируются: на клиенте инвентари null
    private boolean hasGel = false;
    private boolean canOutput = false;
    private boolean hasEnergy = false;

    // ---------------- кэши структуры ----------------
    private final List<BlockPos> ventPositions = new ArrayList<>();
    private final List<MTEVoidFilterBlock> cachedFilters = new ArrayList<>();
    private MTEVoidRiftScanner cachedScanner;

    // ---------------- diff-синхронизация ----------------
    private int lastSyncedSeconds = -1;
    private boolean lastSyncedRift = false;
    private boolean lastSyncedFilters = false;
    private boolean lastSyncedActive = false;
    private boolean lastSyncedWorking = false;
    private boolean lastSyncedGel = false;
    private boolean lastSyncedOutput = false;
    private boolean lastSyncedEnergy = false;

    public VoidCollectorHandler(VTVoidDustCollector controller) {
        this.controller = controller;
    }

    // ---------------- чистые геттеры (безопасны для рендера и GUI) ----------------
    public int getProgressTicks() {
        return progressTicks;
    }

    public boolean isActive() {
        return isActive;
    }

    public boolean isWorkingEnabled() {
        return workingEnabled;
    }

    public boolean isVoidRiftOpen() {
        return voidRiftOpen;
    }

    public boolean areFiltersValid() {
        return filtersValid;
    }

    public boolean hasGel() {
        return hasGel;
    }

    public boolean canOutput() {
        return canOutput;
    }

    public boolean hasEnergy() {
        return hasEnergy;
    }

    public void setWorkingEnabled(boolean enabled) {
        World world = controller.getWorld();
        if (world == null || world.isRemote) return;
        if (this.workingEnabled == enabled) return;
        this.workingEnabled = enabled;
        controller.markDirty();
    }

    // ---------------- жизненный цикл структуры ----------------
    public void onStructureFormed(IEnergyContainer energy, IMultipleTankHandler inputs,
                                  IMultipleTankHandler outputs) {
        cacheStructureParts();
        cacheVentPositions();          // объём сканируем один раз
        refreshRift();
        refreshFilters();
        refreshConditions(energy, inputs, outputs);
        setVentsActive(isActive);      // согласуем блоки с isActive из NBT
    }

    public void onStructureInvalidated() {
        revertVentsToInactive();       // пока кэш ещё жив
        this.isActive = false;
        // progressTicks НЕ сбрасываем: случайный слом кейсинга не обнуляет цикл
        this.voidRiftOpen = false;
        this.filtersValid = false;
        this.hasGel = false;
        this.canOutput = false;
        this.hasEnergy = false;
        ventPositions.clear();
        cachedFilters.clear();
        cachedScanner = null;
        // сеть и рендер — через syncStatusIfNeeded(true) в контроллере
    }

    private void cacheStructureParts() {
        cachedFilters.clear();
        cachedFilters.addAll(controller.getAbilities(MTEVoidFilterBlock.VOID_FILTER_ABILITY));
        List<MTEVoidRiftScanner> scanners = controller.getAbilities(MTEVoidRiftScanner.VOID_RIFT_SCANNER_ABILITY);
        cachedScanner = scanners.isEmpty() ? null : scanners.get(0);
    }

    public void refreshRift() {
        this.voidRiftOpen = cachedScanner != null && cachedScanner.scanBelow();
    }

    public void refreshFilters() {
        if (cachedFilters.size() != REQUIRED_FILTERS) {
            this.filtersValid = false;
            return;
        }
        for (MTEVoidFilterBlock filter : cachedFilters) {
            if (!filter.hasValidFilter()) {
                this.filtersValid = false;
                return;
            }
        }
        this.filtersValid = true;
    }

    public void refreshScannerAndFilters() {
        refreshRift();
        refreshFilters();
    }

    private void refreshConditions(IEnergyContainer energy, IMultipleTankHandler inputs,
                                   IMultipleTankHandler outputs) {
        this.hasGel = hasInputGel(inputs);
        this.canOutput = canFitOutput(outputs);
        this.hasEnergy = hasEnoughEnergy(energy);
    }

    // ---------------- тик ----------------
    public void updateTick(IEnergyContainer energyContainer, IMultipleTankHandler inputs,
                           IMultipleTankHandler outputs) {
        if (controller.getOffsetTimer() % RIFT_SCAN_INTERVAL == 0) {
            refreshRift();             // дорогой scanBelow — раз в секунду
        }
        refreshFilters();              // по кэшу, дёшево — каждый тик
        refreshConditions(energyContainer, inputs, outputs);

        if (!workingEnabled || !voidRiftOpen || !filtersValid) {
            setActive(false);
            return;
        }

        // Цикл уже оплачен: пробуем завершить ДО списания энергии
        if (progressTicks >= CYCLE_DURATION) {
            if (tryCompleteCycle(inputs, outputs)) {
                progressTicks = 0;
                refreshConditions(energyContainer, inputs, outputs);
            } else {
                setActive(hasGel && canOutput);   // на удержании энергию не тратим
                return;
            }
        }

        if (!filtersValid || !hasGel || !canOutput || !hasEnergy) {
            setActive(false);
            return;
        }

        long delta = energyContainer.changeEnergy(-EU_PER_TICK);
        if (Math.abs(delta) < EU_PER_TICK) {
            if (delta != 0) {
                energyContainer.changeEnergy(-delta);   // возврат частично списанного
            }
            setActive(false);
            return;
        }

        setActive(true);
        if (progressTicks < CYCLE_DURATION) progressTicks++;
    }

    private boolean tryCompleteCycle(IMultipleTankHandler inputs, IMultipleTankHandler outputs) {
        if (inputs == null || outputs == null) return false;

        FluidStack drained = inputs.drain(VTMaterials.void_capture_gel.getFluid(GEL_PER_CYCLE), true);
        if (drained == null || drained.amount < GEL_PER_CYCLE) {
            if (drained != null && drained.amount > 0) inputs.fill(drained, true);
            return false;
        }

        int filled = outputs.fill(VTMaterials.void_saturated_gel.getFluid(GEL_PER_CYCLE), true);
        if (filled < GEL_PER_CYCLE) {
            inputs.fill(drained, true);
            if (filled > 0) outputs.drain(VTMaterials.void_saturated_gel.getFluid(filled), true);
            return false;
        }

        for (MTEVoidFilterBlock filter : cachedFilters) {
            filter.damageFilter(1);
        }
        refreshFilters();
        controller.markDirty();
        return true;
    }

    // ---------------- проверки ресурсов ----------------
    public boolean hasInputGel(IMultipleTankHandler inputs) {
        if (inputs == null) return false;
        FluidStack drained = inputs.drain(VTMaterials.void_capture_gel.getFluid(GEL_PER_CYCLE), false);
        return drained != null && drained.amount >= GEL_PER_CYCLE;
    }

    public boolean canFitOutput(IMultipleTankHandler outputs) {
        if (outputs == null) return false;
        return outputs.fill(VTMaterials.void_saturated_gel.getFluid(GEL_PER_CYCLE), false) == GEL_PER_CYCLE;
    }

    public boolean hasEnoughEnergy(IEnergyContainer energyContainer) {
        return energyContainer != null && energyContainer.getEnergyStored() >= EU_PER_TICK;
    }

    // ---------------- активность и вентили ----------------
    private void setActive(boolean active) {
        if (this.isActive == active) return;
        this.isActive = active;
        setVentsActive(active);
        controller.markDirty();

        World world = controller.getWorld();
        if (world != null && !world.isRemote) {
            controller.writeCustomData(GregtechDataCodes.WORKABLE_ACTIVE, buf -> buf.writeBoolean(active));
            controller.scheduleRenderUpdate();
        }
    }

    private void setVentsActive(boolean active) {
        World world = controller.getWorld();
        if (world == null || world.isRemote || !controller.isStructureFormed()) return;
        IBlockState toState = getVentCasingState(active);
        for (BlockPos pos : ventPositions) {
            setVentIfPresent(world, pos, toState);
        }
    }

    // Без guard isStructureFormed — вызывается в момент инвалидации
    private void revertVentsToInactive() {
        World world = controller.getWorld();
        if (world == null || world.isRemote) return;
        IBlockState inactive = getVentCasingState(false);
        for (BlockPos pos : ventPositions) {
            setVentIfPresent(world, pos, inactive);
        }
    }

    // Трогаем только позиции, где реально стоит casing вентиля
    private void setVentIfPresent(World world, BlockPos pos, IBlockState toState) {
        IBlockState current = world.getBlockState(pos);
        if (!current.equals(getVentCasingState(false)) && !current.equals(getVentCasingState(true))) return;
        if (!current.equals(toState)) {
            world.setBlockState(pos, toState, 2);
        }
    }

    public static IBlockState getVentCasingState(boolean active) {
        return VTMetaBlocks.ACTIVE_BLOCK_CASING.getState(
                active ? VTActiveBlockCasing.CasingType.VENT_CASING_ACTIVE :
                        VTActiveBlockCasing.CasingType.VENT_CASING);
    }

    private void cacheVentPositions() {
        ventPositions.clear();
        World world = controller.getWorld();
        if (world == null) return;

        BlockPos center = controller.getPos();
        IBlockState inactive = getVentCasingState(false);
        IBlockState active = getVentCasingState(true);

        for (BlockPos pos : BlockPos.getAllInBoxMutable(center.add(-8, -1, -8), center.add(8, 10, 8))) {
            IBlockState s = world.getBlockState(pos);
            if (s.equals(inactive) || s.equals(active)) {
                ventPositions.add(pos.toImmutable());   // обязательно копия
            }
        }
    }

    // ---------------- синхронизация и NBT ----------------
    public boolean needsStatusSync() {
        return progressTicks / 20 != lastSyncedSeconds || voidRiftOpen != lastSyncedRift ||
                filtersValid != lastSyncedFilters || isActive != lastSyncedActive ||
                workingEnabled != lastSyncedWorking || hasGel != lastSyncedGel || canOutput != lastSyncedOutput ||
                hasEnergy != lastSyncedEnergy;
    }

    public void markStatusSynced() {
        lastSyncedSeconds = progressTicks / 20;
        lastSyncedRift = voidRiftOpen;
        lastSyncedFilters = filtersValid;
        lastSyncedActive = isActive;
        lastSyncedWorking = workingEnabled;
        lastSyncedGel = hasGel;
        lastSyncedOutput = canOutput;
        lastSyncedEnergy = hasEnergy;
    }

    public void writeSyncData(PacketBuffer buf) {
        buf.writeVarInt(progressTicks);
        buf.writeBoolean(isActive);
        buf.writeBoolean(workingEnabled);
        buf.writeBoolean(voidRiftOpen);
        buf.writeBoolean(filtersValid);
        buf.writeBoolean(hasGel);
        buf.writeBoolean(canOutput);
        buf.writeBoolean(hasEnergy);
    }

    public void readSyncData(PacketBuffer buf) {
        this.progressTicks = buf.readVarInt();
        this.isActive = buf.readBoolean();
        this.workingEnabled = buf.readBoolean();
        this.voidRiftOpen = buf.readBoolean();
        this.filtersValid = buf.readBoolean();
        this.hasGel = buf.readBoolean();
        this.canOutput = buf.readBoolean();
        this.hasEnergy = buf.readBoolean();
        controller.scheduleRenderUpdate();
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
