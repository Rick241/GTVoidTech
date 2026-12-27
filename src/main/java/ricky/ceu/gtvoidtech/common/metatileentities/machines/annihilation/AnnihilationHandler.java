package ricky.ceu.gtvoidtech.common.metatileentities.machines.annihilation;

import java.util.List;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;

import gregtech.api.GTValues;
import gregtech.api.capability.IEnergyContainer;
import gregtech.api.capability.IMultipleTankHandler;
import gregtech.api.unification.OreDictUnifier;
import gregtech.api.unification.material.Materials;
import gregtech.api.unification.ore.OrePrefix;

import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.common.entity.EntityCollapsarBlast;
import ricky.ceu.gtvoidtech.common.metatileentities.hatch.MTEAntimatterHatch;

public class AnnihilationHandler {

    public enum ReactorPhase {
        OFFLINE,
        STARTUP,
        STEADY_STATE,
        EMERGENCY_VENT
    }

    public static final int STARTUP_DURATION_TICKS = 600; // 30 секунд раскрутки катушек и вакуумирования
    public static final int INJECTION_INTERVAL = 20;      // 1 импульс впрыска антиматерии в секунду
    public static final long MAGNET_COIL_EU_PER_TICK = GTValues.V[GTValues.UHV]; // Подпитка магнитных катушек и крио
    public static final long MAGNET_BUFFER_MAX = 2_000_000_000L; // Резервный буфер катушек на ~10 сек

    public static final int AMBIENT_TEMP = 300;
    public static final int OPTIMAL_BLANKET_TEMP = 3200;
    public static final int MELTDOWN_BLANKET_TEMP = 5500;

    private final VTAnnihilationReactor controller;

    private ReactorPhase phase = ReactorPhase.OFFLINE;
    private boolean reactorEnabled = false;
    private int startupTicks = 0;
    private int injectionTimer = 0;

    private long magnetBufferEU = 0L;
    private double magneticFieldPercent = 0.0; // 0..100%
    private int blanketTemp = AMBIENT_TEMP;
    private double chamberPressurePercent = 0.0; // 0..100% (100% = разрыв корпуса)
    private double gammaInstability = 0.0;       // 0..100% (100% = гамма-взрыв)
    private int lastPlasmaRate = 0;

    // Для diff-синхронизации с GUI клиента
    private ReactorPhase lastSyncedPhase = null;
    private double lastSyncedField = -1.0;
    private int lastSyncedTemp = -1;
    private double lastSyncedPressure = -1.0;
    private double lastSyncedInstability = -1.0;
    private int lastSyncedPlasma = -1;
    private boolean lastSyncedEnabled = false;

    public AnnihilationHandler(VTAnnihilationReactor controller) {
        this.controller = controller;
    }

    public ReactorPhase getPhase() {
        return phase;
    }

    public boolean isReactorEnabled() {
        return reactorEnabled;
    }

    public int getStartupTicks() {
        return startupTicks;
    }

    public long getMagnetBufferEU() {
        return magnetBufferEU;
    }

    public double getMagneticFieldPercent() {
        return magneticFieldPercent;
    }

    public int getBlanketTemp() {
        return blanketTemp;
    }

    public double getChamberPressurePercent() {
        return chamberPressurePercent;
    }

    public double getGammaInstability() {
        return gammaInstability;
    }

    public int getLastPlasmaRate() {
        return lastPlasmaRate;
    }

    public void setReactorEnabled(boolean enabled) {
        this.reactorEnabled = enabled;
        if (!enabled && phase != ReactorPhase.OFFLINE) {
            this.phase = ReactorPhase.EMERGENCY_VENT;
        }
        controller.markDirty();
    }

    public void triggerEmergencyVent() {
        this.reactorEnabled = false;
        this.phase = ReactorPhase.EMERGENCY_VENT;
        this.startupTicks = 0;
        this.lastPlasmaRate = 0;
        controller.markDirty();
    }

    public void onStructureInvalidated() {
        this.phase = ReactorPhase.OFFLINE;
        this.reactorEnabled = false;
        this.startupTicks = 0;
        this.magneticFieldPercent = 0.0;
        this.lastPlasmaRate = 0;
    }

    public BlockPos getCenterPos() {
        return controller.getPos().offset(controller.getFrontFacing().getOpposite(), AnnihilationStructure.CENTER);
    }

    // ---------------- Тиковая симуляция ----------------

    public void updateTick(IEnergyContainer energyContainers, IMultipleTankHandler inputs,
                           IMultipleTankHandler outputs) {
        World world = controller.getWorld();
        if (world == null || world.isRemote) return;

        // 1. Подпитка капсульного порта антиматерии
        List<MTEAntimatterHatch> hatches = controller.getAbilities(MTEAntimatterHatch.ANTIMATTER_HATCH_ABILITY);
        MTEAntimatterHatch amHatch = hatches.isEmpty() ? null : hatches.get(0);
        if (amHatch != null) {
            amHatch.tickCellContainment(energyContainers);
        }

        // 2. Подпитка резервного буфера магнитных катушек
        chargeMagnetBuffer(energyContainers);

        // 3. Управление магнитным полем
        boolean wantsField = reactorEnabled || phase == ReactorPhase.STEADY_STATE || magneticFieldPercent > 0;
        if (reactorEnabled || (phase == ReactorPhase.STEADY_STATE && chamberPressurePercent > 5.0)) {
            if (consumeCoilEnergy(MAGNET_COIL_EU_PER_TICK)) {
                magneticFieldPercent = Math.min(100.0, magneticFieldPercent + 0.5);
            } else {
                // Потеря питания катушек!
                magneticFieldPercent = Math.max(0.0, magneticFieldPercent - 2.5);
            }
        } else {
            magneticFieldPercent = Math.max(0.0, magneticFieldPercent - 0.5);
        }

        // 4. Криогенное охлаждение (Liquid Helium -> Helium)
        boolean hasCryo = consumeCryogen(inputs);
        if (hasCryo) {
            blanketTemp = Math.max(AMBIENT_TEMP, blanketTemp - 18);
        } else {
            // Без криогеники бланкет остывает медленно, а в реакции быстро перегревается
            blanketTemp = Math.max(AMBIENT_TEMP, blanketTemp - 2);
        }

        // 5. Логика фаз реактора
        switch (phase) {
            case OFFLINE:
                lastPlasmaRate = 0;
                chamberPressurePercent = Math.max(0.0, chamberPressurePercent - 0.5);
                gammaInstability = Math.max(0.0, gammaInstability - 0.5);
                if (reactorEnabled) {
                    phase = ReactorPhase.STARTUP;
                    startupTicks = 0;
                }
                break;

            case STARTUP:
                lastPlasmaRate = 0;
                if (!reactorEnabled) {
                    phase = ReactorPhase.EMERGENCY_VENT;
                    break;
                }
                if (magneticFieldPercent >= 80.0 && hasCryo) {
                    startupTicks++;
                    if (startupTicks >= STARTUP_DURATION_TICKS && magneticFieldPercent >= 99.5) {
                        phase = ReactorPhase.STEADY_STATE;
                        injectionTimer = 0;
                    }
                }
                break;

            case STEADY_STATE:
                if (!reactorEnabled) {
                    phase = ReactorPhase.EMERGENCY_VENT;
                    break;
                }
                if (++injectionTimer >= INJECTION_INTERVAL) {
                    injectionTimer = 0;
                    performAnnihilationPulse(amHatch, inputs, outputs, hasCryo);
                }
                break;

            case EMERGENCY_VENT:
                lastPlasmaRate = 0;
                chamberPressurePercent = Math.max(0.0, chamberPressurePercent - 2.0);
                gammaInstability = Math.max(0.0, gammaInstability - 1.5);
                if (chamberPressurePercent <= 0.0 && magneticFieldPercent <= 5.0) {
                    phase = ReactorPhase.OFFLINE;
                }
                break;
        }

        // 6. Проверка аварийных условий (потеря поля при реакции, перегрев бланкета, разрыв от давления)
        evaluateSafetyHazards(world);
    }

    private void performAnnihilationPulse(MTEAntimatterHatch amHatch, IMultipleTankHandler inputs,
                                          IMultipleTankHandler outputs, boolean hasCryo) {
        // Проверка наличия заряженной капсулы с антиматерией (1 mB на импульс)
        if (amHatch == null || !amHatch.hasChargedAntimatterCell()) {
            // Безопасный останов впрыска (п. 8.6 ТЗ)
            lastPlasmaRate = 0;
            phase = ReactorPhase.EMERGENCY_VENT;
            reactorEnabled = false;
            return;
        }

        // Проверка рабочего тела: 4000 mB Гелия (gas) за импульс
        FluidStack heliumReq = Materials.Helium.getFluid(4000);
        FluidStack drainedHelium = inputs != null ? inputs.drain(heliumReq, false) : null;
        if (drainedHelium == null || drainedHelium.amount < 4000) {
            lastPlasmaRate = 0;
            chamberPressurePercent += 8.0; // Без рабочего тела тепло не снимается
            blanketTemp += 350;
            return;
        }

        // Проверка тяжёлой мишени: 1000 mB расплавленного Свинца (Lead) ИЛИ Лития (Lithium)
        boolean useLithium = false;
        FluidStack leadReq = Materials.Lead.getFluid(1000);
        FluidStack lithReq = Materials.Lithium.getFluid(1000);
        FluidStack drainedTarget = inputs.drain(leadReq, false);
        if (drainedTarget == null || drainedTarget.amount < 1000) {
            drainedTarget = inputs.drain(lithReq, false);
            if (drainedTarget == null || drainedTarget.amount < 1000) {
                // Засор/отсутствие мишени (п. 8.5 ТЗ)
                lastPlasmaRate = 0;
                blanketTemp += 450;
                gammaInstability += 12.0;
                return;
            }
            useLithium = true;
        }

        // Списываем 1 mB антиматерии, 4000 mB Гелия и 1000 mB мишени
        if (!amHatch.consumeAntimatter(1)) return;
        inputs.drain(heliumReq, true);
        inputs.drain(useLithium ? lithReq : leadReq, true);

        // Нагрев бланкета и выработка горячей плазмы Гелия (4000 mB/сек = 200 mB/t)
        blanketTemp += hasCryo ? 280 : 650;
        int plasmaOutMb = 4000;
        FluidStack hotPlasma = Materials.Helium.getPlasma(plasmaOutMb);
        int filled = outputs != null ? outputs.fill(hotPlasma, true) : 0;
        if (filled < plasmaOutMb) {
            // Выходной контур плазмы переполнен -> скачок давления в камере!
            chamberPressurePercent += ((plasmaOutMb - filled) / (double) plasmaOutMb) * 20.0;
        } else {
            chamberPressurePercent = Math.min(65.0, Math.max(25.0, chamberPressurePercent - 2.0));
        }
        lastPlasmaRate = filled / 20; // mB/t
        // Выдача отработанного шлака бланкета в Item Output Bus
        if (VTMaterials.SpentLeadBlanket != null && VTMaterials.TritiatedLithiumSlag != null) {
            net.minecraft.item.ItemStack slag = OreDictUnifier.get(OrePrefix.dust,
                    useLithium ? VTMaterials.TritiatedLithiumSlag : VTMaterials.SpentLeadBlanket, 1);
            controller.exportSlagItem(slag);
        }
    }

    private void evaluateSafetyHazards(World world) {
        boolean activeReaction = (phase == ReactorPhase.STEADY_STATE) || (chamberPressurePercent > 15.0);
        // 1. Потеря магнитного поля при наличии плазмы/антиматерии -> рост гамма-нестабильности
        if (activeReaction && magneticFieldPercent < 75.0) {
            gammaInstability += (75.0 - magneticFieldPercent) * 0.08;
        } else if (gammaInstability > 0.0) {
            gammaInstability = Math.max(0.0, gammaInstability - 0.25);
        }
        // 2. Перегрев бланкета выше 5500K (мелтдаун)
        if (blanketTemp >= MELTDOWN_BLANKET_TEMP) {
            gammaInstability += 1.5;
            chamberPressurePercent += 1.2;
        }
        // 3. Критический порог 100% -> Гамма-взрыв и уничтожение куба 9x9x9
        if (gammaInstability >= 100.0 || chamberPressurePercent >= 100.0) {
            triggerGammaExplosion(world);
        }
    }

    private void triggerGammaExplosion(World world) {
        BlockPos center = getCenterPos();
        AnnihilationStructure.destroyCube(world, center, controller.getPos());

        // Визуальная ударная волна и звук
        world.spawnEntity(
                new EntityCollapsarBlast(world, center.getX() + 0.5, center.getY() + 0.5, center.getZ() + 0.5));
        world.createExplosion(null, center.getX() + 0.5, center.getY() + 0.5, center.getZ() + 0.5, 10.0F, false);

        // Идеально круглый сферический кратер радиусом 24 блока
        int craterRadius = 24;
        BlockPos.MutableBlockPos mut = new BlockPos.MutableBlockPos();
        for (int dx = -craterRadius; dx <= craterRadius; dx++) {
            for (int dy = -craterRadius; dy <= craterRadius; dy++) {
                for (int dz = -craterRadius; dz <= craterRadius; dz++) {
                    double distSq = dx * dx + dy * dy + dz * dz;
                    // Небольшой случайный шум (0.94..1.0) только на самой кромке сферы для естественного края
                    double edgeNoise = 0.94 + world.rand.nextDouble() * 0.06;
                    if (distSq <= (craterRadius * craterRadius) * edgeNoise) {
                        mut.setPos(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                        if (mut.getY() <= 0) continue; // Не пробиваем нижний бедрок
                        net.minecraft.block.state.IBlockState state = world.getBlockState(mut);
                        if (!state.getBlock().isAir(state, world, mut) && state.getBlockHardness(world, mut) >= 0) {
                            world.setBlockState(mut, net.minecraft.init.Blocks.AIR.getDefaultState(), 2);
                        }
                    }
                }
            }
        }
    }

    private void chargeMagnetBuffer(IEnergyContainer energyContainers) {
        if (energyContainers == null || magnetBufferEU >= MAGNET_BUFFER_MAX) return;
        long space = MAGNET_BUFFER_MAX - magnetBufferEU;
        long available = energyContainers.getEnergyStored();
        long toDraw = Math.min(space, Math.min(available, MAGNET_COIL_EU_PER_TICK * 2));
        if (toDraw > 0) {
            energyContainers.removeEnergy(toDraw);
            magnetBufferEU += toDraw;
        }
    }

    private boolean consumeCoilEnergy(long amount) {
        if (magnetBufferEU >= amount) {
            magnetBufferEU -= amount;
            return true;
        }
        return false;
    }

    private boolean consumeCryogen(IMultipleTankHandler inputs) {
        if (inputs == null) return false;
        FluidStack cryoReq = Materials.Helium.getFluid(20); // 20 mB/t криогенного жидкого гелия
        FluidStack drained = inputs.drain(cryoReq, true);
        return drained != null && drained.amount >= 20;
    }

    // ---------------- Синхронизация и NBT ----------------
    public boolean needsSync() {
        return lastSyncedPhase != phase || Math.abs(lastSyncedField - magneticFieldPercent) >= 0.5 ||
                Math.abs(lastSyncedTemp - blanketTemp) >= 5 ||
                Math.abs(lastSyncedPressure - chamberPressurePercent) >= 0.5 ||
                Math.abs(lastSyncedInstability - gammaInstability) >= 0.5 || lastSyncedPlasma != lastPlasmaRate ||
                lastSyncedEnabled != reactorEnabled;
    }

    public void markSynced() {
        lastSyncedPhase = phase;
        lastSyncedField = magneticFieldPercent;
        lastSyncedTemp = blanketTemp;
        lastSyncedPressure = chamberPressurePercent;
        lastSyncedInstability = gammaInstability;
        lastSyncedPlasma = lastPlasmaRate;
        lastSyncedEnabled = reactorEnabled;
    }

    public void writeSyncData(PacketBuffer buf) {
        buf.writeByte(phase.ordinal());
        buf.writeBoolean(reactorEnabled);
        buf.writeVarInt(startupTicks);
        buf.writeLong(magnetBufferEU);
        buf.writeDouble(magneticFieldPercent);
        buf.writeVarInt(blanketTemp);
        buf.writeDouble(chamberPressurePercent);
        buf.writeDouble(gammaInstability);
        buf.writeVarInt(lastPlasmaRate);
    }

    public void readSyncData(PacketBuffer buf) {
        ReactorPhase[] values = ReactorPhase.values();
        int ord = buf.readByte();
        this.phase = (ord >= 0 && ord < values.length) ? values[ord] : ReactorPhase.OFFLINE;
        this.reactorEnabled = buf.readBoolean();
        this.startupTicks = buf.readVarInt();
        this.magnetBufferEU = buf.readLong();
        this.magneticFieldPercent = buf.readDouble();
        this.blanketTemp = buf.readVarInt();
        this.chamberPressurePercent = buf.readDouble();
        this.gammaInstability = buf.readDouble();
        this.lastPlasmaRate = buf.readVarInt();
    }

    public void writeToNBT(NBTTagCompound data) {
        data.setString("Phase", phase.name());
        data.setBoolean("ReactorEnabled", reactorEnabled);
        data.setInteger("StartupTicks", startupTicks);
        data.setLong("MagnetBuffer", magnetBufferEU);
        data.setDouble("MagneticField", magneticFieldPercent);
        data.setInteger("BlanketTemp", blanketTemp);
        data.setDouble("ChamberPressure", chamberPressurePercent);
        data.setDouble("GammaInstability", gammaInstability);
    }

    public void readFromNBT(NBTTagCompound data) {
        if (data.hasKey("Phase")) {
            try {
                phase = ReactorPhase.valueOf(data.getString("Phase"));
            } catch (Exception ignored) {}
        }
        reactorEnabled = data.getBoolean("ReactorEnabled");
        startupTicks = data.getInteger("StartupTicks");
        magnetBufferEU = data.getLong("MagnetBuffer");
        magneticFieldPercent = data.getDouble("MagneticField");
        if (data.hasKey("BlanketTemp")) blanketTemp = data.getInteger("BlanketTemp");
        chamberPressurePercent = data.getDouble("ChamberPressure");
        gammaInstability = data.getDouble("GammaInstability");
    }
}
