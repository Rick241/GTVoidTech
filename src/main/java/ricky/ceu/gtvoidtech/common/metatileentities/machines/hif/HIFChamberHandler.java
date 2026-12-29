package ricky.ceu.gtvoidtech.common.metatileentities.machines.hif;

import java.util.List;
import java.util.Objects;

import gregtech.api.GregTechAPI;
import gregtech.api.block.IHeatingCoilBlockStats;
import gregtech.common.blocks.BlockWireCoil;
import gregtech.common.blocks.MetaBlocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fluids.FluidStack;

import gregtech.api.GTValues;
import gregtech.api.capability.IMultipleTankHandler;

import ricky.ceu.gtvoidtech.api.util.GTVoidTechTraceabilityPredicate;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockWireCoil;

public class HIFChamberHandler {

    public static final int ARGON_PER_PRESSURE = 1000;
    public static final int PRESSURIZE_INTERVAL = 20;
    public static final int ARGON_PER_SECOND = 10000;
    public static final int PURITY_PER_FULL_PRESSURE = 20;
    public static final int PURITY_DECAY_INTERVAL = 40;
    public static final int FILTER_REGEN_INTERVAL = 100;
    public static final int AMBIENT_TEMP = 300;
    public static final long ENERGY_PER_PRESSURIZE = GTValues.VA[GTValues.EV];
    public static final int GRAPHITE_COIL_TEMP = VTBlockWireCoil.CoilType.GRAPHITE_COIL.getTemperature();
    public static final int CUPRONICKEL_COIL_TEMP = BlockWireCoil.CoilType.CUPRONICKEL.getCoilTemperature();

    private boolean hasHeatingEnergy = false;
    private boolean lastSyncedHasEnergy = false;

    private final VTHotIsostaticFurnace controller;

    private int casingTier = 0;
    private int coilTemperature = 0;
    private boolean hasGraphiteCoil = false;
    private int targetPressure = 5;
    private int currentPressure = 5;
    private int targetTemperature = AMBIENT_TEMP;
    private int currentTemperature = AMBIENT_TEMP;
    private int purity = 0;
    private int argonBuffer = 0;
    private boolean pressurizingMode = false;
    private HIFGasProfile activeGas = HIFGasProfile.NONE;
    private boolean wasFullyDumped = true;
    private boolean purityGrantedThisCycle = false;
    private int pressurizeTimer = 0;
    private int dumpTimer = 0;
    private int purityDecayTimer = 0;
    private int filterRegenTimer = 0;

    // ✅ Кэш фильтра: заполняется при формировании, не getAbilities() каждый тик
    private GTVoidTechTraceabilityPredicate.IFilterHatch cachedFilter;

    // Поля для diff-синхронизации с клиентом
    private int lastSyncedPressure = -1;
    private int lastSyncedTemp = -1;
    private int lastSyncedPurity = -1;
    private boolean lastSyncedMode = false;
    private HIFGasProfile lastSyncedGas = null;

    public HIFChamberHandler(VTHotIsostaticFurnace controller) {
        this.controller = controller;
    }

    public boolean hasHeatingEnergy() {
        return hasHeatingEnergy;
    }

    // ---------------- Геттеры и сеттеры ----------------
    public int getCasingTier() {
        return casingTier;
    }

    public int getCoilTemperature() {
        return coilTemperature;
    }

    public boolean hasGraphiteCoil() {
        return hasGraphiteCoil;
    }

    public int getTargetPressure() {
        return targetPressure;
    }

    public int getCurrentPressure() {
        return currentPressure;
    }

    public int getTargetTemperature() {
        return targetTemperature;
    }

    public int getCurrentTemperature() {
        return currentTemperature;
    }

    public int getPurity() {
        return purity;
    }

    public boolean isPressurizingMode() {
        return pressurizingMode;
    }

    public HIFGasProfile getActiveGas() {
        return activeGas;
    }

    public void setTargetPressure(int targetPressure) {
        this.targetPressure = Math.max(5, Math.min(getMaxPressure(), targetPressure));
        controller.markDirty();
    }

    public void setTargetTemperature(int targetTemperature) {
        this.targetTemperature = Math.max(AMBIENT_TEMP,
                Math.min(Math.max(AMBIENT_TEMP, coilTemperature), targetTemperature));
        controller.markDirty();
    }

    public int getMaxPressure() {
        int idx = Math.max(0, Math.min(casingTier,
                GTVoidTechTraceabilityPredicate.HIF_PRESSURE_LIMITS.length - 1));
        return GTVoidTechTraceabilityPredicate.HIF_PRESSURE_LIMITS[idx];
    }

    public int getMaxPurity() {
        int coilCap = 0;
        if (coilTemperature >= 9000) coilCap = 100;
        else if (coilTemperature >= 7200) coilCap = 95;
        else if (coilTemperature >= 5400) coilCap = 90;
        else if (coilTemperature >= CUPRONICKEL_COIL_TEMP) coilCap = hasGraphiteCoil ? 85 : 80;
        if (activeGas != HIFGasProfile.NONE) {
            int gasCap = activeGas.maxGasPurity;
            if (hasGraphiteCoil && activeGas == HIFGasProfile.NITROGEN) {
                gasCap -= 10;
            }
            return Math.min(coilCap, gasCap);
        }
        return coilCap;
    }



    // ---------------- Жизненный цикл структуры ----------------
    public void onStructureFormed(int casingTier, int coilTemp, boolean isGraphite) {
        this.casingTier = casingTier;
        this.coilTemperature = coilTemp;
        this.hasGraphiteCoil = isGraphite;

        // Кэшируем фильтр
        List<GTVoidTechTraceabilityPredicate.IFilterHatch> filters = controller.getAbilities(
                GTVoidTechTraceabilityPredicate.FILTER_HATCH_ABILITY);
        this.cachedFilter = filters.isEmpty() ? null : filters.get(0);

        // Адаптируем лимиты к новой катушке
        if (this.targetPressure > getMaxPressure()) this.targetPressure = getMaxPressure();
        if (this.currentPressure > getMaxPressure()) this.currentPressure = getMaxPressure();
        if (this.targetTemperature > this.coilTemperature) this.targetTemperature = this.coilTemperature;
        if (this.purity > getMaxPurity()) this.purity = getMaxPurity();
    }

    public void onStructureInvalidated() {
        this.coilTemperature = 0;
        this.casingTier = 0;
        this.pressurizingMode = false;
        this.hasGraphiteCoil = false;
        this.hasHeatingEnergy = false;
        this.cachedFilter = null;
    }


    public void togglePressurizingMode() {
        this.pressurizingMode = !this.pressurizingMode;
        this.pressurizeTimer = 0;
        this.dumpTimer = 0;
        controller.markDirty();
    }

    public void onRecipeCompleted() {
        // ✅ Используем кэш вместо getAbilities()
        if (cachedFilter != null && cachedFilter.hasValidFilter()) {
            cachedFilter.damageFilter(1);
        }
        purity = Math.max(0, purity - 1);
        controller.markDirty();
    }

    // ---------------- Тиковое обновление ----------------
    public void updateTick() {
        // ✅ Используем кэш вместо getAbilities() каждый тик
        GTVoidTechTraceabilityPredicate.IFilterHatch activeFilter = (cachedFilter != null &&
                cachedFilter.hasValidFilter()) ? cachedFilter : null;

        boolean hasGasAndPressure = argonBuffer > 0 && currentPressure > 5 && activeGas != HIFGasProfile.NONE;
        int maxPurity = getMaxPurity();

        // 1. Регенерация чистоты активным фильтром
        if (activeFilter != null && hasGasAndPressure && purity < maxPurity) {
            filterRegenTimer++;
            if (filterRegenTimer >= FILTER_REGEN_INTERVAL) {
                filterRegenTimer = 1;
                purity = Math.min(maxPurity, purity + 1);
                activeFilter.damageFilter(1);
                controller.markDirty();
            }
        } else {
            filterRegenTimer = 0;
        }

        // 2. Плавный нагрев / остывание
        if (controller.getOffsetTimer() % 20 == 0) {
            updateTemperature();
        }

        // 3. Нагнетание или сброс давления
        if (pressurizingMode) {
            if (++pressurizeTimer >= PRESSURIZE_INTERVAL) {
                pressurizeTimer = 0;
                doPressurizeCycle();
            }
        } else {
            if (++dumpTimer >= PRESSURIZE_INTERVAL) {
                dumpTimer = 0;
                dumpBufferToOutput();
            }
        }

        // 4. Деградация чистоты без давления и фильтра
        if (!hasGasAndPressure && activeFilter == null && purity > 0) {
            if (++purityDecayTimer >= PURITY_DECAY_INTERVAL) {
                purityDecayTimer = 0;
                purity = Math.max(0, purity - 1);
                controller.markDirty();
            }
        } else {
            purityDecayTimer = 0;
        }
    }

    private void updateTemperature() {
        if (currentTemperature == targetTemperature && targetTemperature <= AMBIENT_TEMP) {
            this.hasHeatingEnergy = false;
            return;
        }

        double gasMult = activeGas != HIFGasProfile.NONE ? activeGas.thermalMultiplier : 1.0;
        if (hasGraphiteCoil && activeGas != HIFGasProfile.NONE && activeGas != HIFGasProfile.NITROGEN) {
            gasMult *= 1.25;
        }
        int step = Math.max(5, (int) Math.round(15 * gasMult));

        // Расход энергии на нагрев ИЛИ поддержание температуры (> 300K)
        if (currentTemperature < targetTemperature || currentTemperature > AMBIENT_TEMP) {
            long hatchVoltage = controller.getHatchVoltage();
            // При максимальной температуре тратится полный тир люка (например, 8192 EU для IV)
            // Минимум — 25% от тира люка при низких температурах
            double tempRatio = Math.max(0.25,
                    (double) Math.max(currentTemperature, targetTemperature) / Math.max(1, coilTemperature));
            long requiredEnergy = Math.max(1L, Math.round(hatchVoltage * tempRatio));

            // На удержание уже набранной температуры тратим в 4 раза меньше
            if (currentTemperature >= targetTemperature) {
                requiredEnergy = Math.max(1L, requiredEnergy / 4);
            }

            if (controller.consumeChamberEnergy(requiredEnergy)) {
                this.hasHeatingEnergy = true;
                if (currentTemperature < targetTemperature) {
                    currentTemperature = Math.min(targetTemperature, currentTemperature + step);
                }
                controller.markDirty();
                return;
            } else {
                this.hasHeatingEnergy = false;
            }
        }

        // Если энергии не хватило или целевая температура снижена — остываем
        if (currentTemperature > AMBIENT_TEMP) {
            int coolStep = Math.max(3, step / 2);
            int floorTemp = (currentTemperature > targetTemperature) ? targetTemperature : AMBIENT_TEMP;
            currentTemperature = Math.max(floorTemp, currentTemperature - coolStep);
            controller.markDirty();
        }
    }


    private void doPressurizeCycle() {
        int targetBuf = targetPressure * ARGON_PER_PRESSURE;
        if (argonBuffer >= targetBuf) {
            argonBuffer = targetBuf;
            currentPressure = targetPressure;
            grantPurityIfEligible();
            controller.markDirty();
            return;
        }
        HIFGasProfile gasToDrain = (argonBuffer > 0 && activeGas != HIFGasProfile.NONE) ? activeGas :
                HIFGasProfile.detectFromTanks(controller.getInputFluidInventory());
        if (gasToDrain == HIFGasProfile.NONE || !controller.consumeChamberEnergy(ENERGY_PER_PRESSURIZE)) {
            pressurizingMode = false;
            controller.markDirty();
            return;
        }
        if (drainWorkingGas(ARGON_PER_SECOND, gasToDrain)) {
            this.activeGas = gasToDrain;
            argonBuffer = Math.min(targetBuf, argonBuffer + ARGON_PER_SECOND);
            currentPressure = Math.max(5, argonBuffer / ARGON_PER_PRESSURE);
            grantPurityIfEligible();
            controller.markDirty();
        } else {
            pressurizingMode = false;
            controller.markDirty();
        }
    }

    // ✅ Убран sendChatStatus — чистая логика без побочных эффектов
    private void grantPurityIfEligible() {
        int maxPurity = getMaxPurity();
        if (currentPressure >= targetPressure && targetPressure >= 150 && wasFullyDumped && !purityGrantedThisCycle) {
            if (purity < maxPurity) {
                purity = Math.min(maxPurity, purity + PURITY_PER_FULL_PRESSURE);
            }
            purityGrantedThisCycle = true;
            wasFullyDumped = false;
        }
    }

    private void dumpBufferToOutput() {
        if (argonBuffer <= 0) {
            if (currentPressure > 5) {
                currentPressure = 5;
                controller.markDirty();
            }
            if (!wasFullyDumped) {
                wasFullyDumped = true;
                purityGrantedThisCycle = false;
                activeGas = HIFGasProfile.NONE;
                controller.markDirty();
            }
            return;
        }
        int toDump = Math.min(ARGON_PER_SECOND, argonBuffer);
        int filled = fillGasToOutput(toDump);
        if (filled > 0) {
            argonBuffer -= filled;
            currentPressure = Math.max(5, argonBuffer / ARGON_PER_PRESSURE);
            if (argonBuffer <= 0) {
                argonBuffer = 0;
                currentPressure = 5;
                wasFullyDumped = true;
                purityGrantedThisCycle = false;
                activeGas = HIFGasProfile.NONE;
            }
            controller.markDirty();
        }
    }

    private boolean drainWorkingGas(int amount, HIFGasProfile profile) {
        IMultipleTankHandler inputs = controller.getInputFluidInventory();
        if (inputs == null) return false;
        FluidStack targetFluid = profile.getFluid(amount);
        if (targetFluid == null) return false;
        FluidStack drained = inputs.drain(targetFluid, true);
        return drained != null && drained.amount >= amount;
    }

    private int fillGasToOutput(int amount) {
        IMultipleTankHandler outputs = controller.getOutputFluidInventory();
        if (outputs == null || activeGas == HIFGasProfile.NONE) return 0;
        FluidStack outputGas = activeGas.getFluid(amount);
        return outputGas != null ? outputs.fill(outputGas, true) : 0;
    }

    // ---------------- NBT и синхронизация ----------------
    public boolean needsSync() {
        return lastSyncedPressure != currentPressure || lastSyncedHasEnergy != hasHeatingEnergy || lastSyncedTemp != currentTemperature ||
                lastSyncedPurity != purity || lastSyncedMode != pressurizingMode ||
                !Objects.equals (lastSyncedGas, activeGas);
    }

    public void markSynced() {
        lastSyncedPressure = currentPressure;
        lastSyncedTemp = currentTemperature;
        lastSyncedPurity = purity;
        lastSyncedMode = pressurizingMode;
        lastSyncedGas = activeGas;
        lastSyncedHasEnergy = hasHeatingEnergy;
    }

    public void writeSyncData(PacketBuffer buf) {
        buf.writeVarInt(casingTier);
        buf.writeVarInt(coilTemperature);
        buf.writeBoolean(hasGraphiteCoil);
        buf.writeVarInt(targetPressure);
        buf.writeVarInt(currentPressure);
        buf.writeVarInt(targetTemperature);
        buf.writeVarInt(currentTemperature);
        buf.writeVarInt(purity);
        buf.writeBoolean(pressurizingMode);
        buf.writeBoolean(hasHeatingEnergy);
        buf.writeByte(activeGas.ordinal());
    }

    public void readSyncData(PacketBuffer buf) {
        this.casingTier = buf.readVarInt();
        this.coilTemperature = buf.readVarInt();
        this.hasGraphiteCoil = buf.readBoolean();
        this.targetPressure = buf.readVarInt();
        this.currentPressure = buf.readVarInt();
        this.targetTemperature = buf.readVarInt();
        this.currentTemperature = buf.readVarInt();
        this.purity = buf.readVarInt();
        this.pressurizingMode = buf.readBoolean();
        this.hasHeatingEnergy = buf.readBoolean();
        int ordinal = buf.readByte();
        HIFGasProfile[] values = HIFGasProfile.values();
        this.activeGas = (ordinal >= 0 && ordinal < values.length) ? values[ordinal] : HIFGasProfile.NONE;
    }

    // ✅ Добавлены casingTier/coilTemp/hasGraphiteCoil в NBT
    public void writeToNBT(NBTTagCompound data) {
        data.setInteger("CasingTier", casingTier);
        data.setInteger("CoilTemperature", coilTemperature);
        data.setBoolean("HasGraphiteCoil", hasGraphiteCoil);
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
    }

    public void readFromNBT(NBTTagCompound data) {
        if (data.hasKey("CasingTier")) casingTier = data.getInteger("CasingTier");
        if (data.hasKey("CoilTemperature")) coilTemperature = data.getInteger("CoilTemperature");
        if (data.hasKey("HasGraphiteCoil")) hasGraphiteCoil = data.getBoolean("HasGraphiteCoil");
        if (data.hasKey("TargetPressure")) targetPressure = data.getInteger("TargetPressure");
        if (data.hasKey("CurrentPressure")) currentPressure = data.getInteger("CurrentPressure");
        if (data.hasKey("TargetTemp")) targetTemperature = data.getInteger("TargetTemp");
        if (data.hasKey("CurrentTemp")) currentTemperature = data.getInteger("CurrentTemp");
        if (data.hasKey("Purity")) purity = data.getInteger("Purity");
        if (data.hasKey("ArgonBuffer")) argonBuffer = data.getInteger("ArgonBuffer");
        if (data.hasKey("PressurizingMode")) pressurizingMode = data.getBoolean("PressurizingMode");
        if (data.hasKey("ActiveGas")) {
            try {
                activeGas = HIFGasProfile.valueOf(data.getString("ActiveGas"));
            } catch (Exception ignored) {
            }
        }
        if (data.hasKey("WasFullyDumped")) wasFullyDumped = data.getBoolean("WasFullyDumped");
        if (data.hasKey("PurityGranted")) purityGrantedThisCycle = data.getBoolean("PurityGranted");
    }
}
