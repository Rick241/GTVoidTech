package ricky.ceu.gtvoidtech.common.metatileentities.machines.annihilation;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.server.SPacketChunkData;
import net.minecraft.server.management.PlayerChunkMapEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import gregtech.api.GTValues;
import gregtech.api.capability.IEnergyContainer;
import gregtech.api.capability.IMultipleTankHandler;
import gregtech.api.unification.OreDictUnifier;
import gregtech.api.unification.material.Materials;
import gregtech.api.unification.ore.OrePrefix;

import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.common.metatileentities.hatch.MTEAntimatterHatch;
import ricky.ceu.gtvoidtech.common.network.PacketCollapsarFlash;
import ricky.ceu.gtvoidtech.common.network.VTNetworkHandler;

public class AnnihilationHandler {

    public enum ReactorPhase {
        OFFLINE,
        STARTUP,
        STEADY_STATE,
        EMERGENCY_VENT
    }

    public static final int STARTUP_DURATION_TICKS = 600;
    public static final int INJECTION_INTERVAL = 20;
    public static final long MAGNET_COIL_EU_PER_TICK = GTValues.V[GTValues.UHV];
    public static final long MAGNET_BUFFER_MAX = 2_000_000_000L;
    public static final int AMBIENT_TEMP = 300;
    public static final int MELTDOWN_BLANKET_TEMP = 5500;

    /** Имена флюидов GTCEu; сверьте по JEI, если в сборке переименованы */
    public static final String FLUID_HELIUM_GAS = "helium";           // теплоноситель
    public static final String FLUID_HELIUM_LIQUID = "liquid_helium"; // охлаждение катушек

    private static final int CRATER_RADIUS = 24;
    private static final double FLASH_RADIUS = 128.0; // локальная вспышка гамма-взрыва

    private final VTAnnihilationReactor controller;

    private ReactorPhase phase = ReactorPhase.OFFLINE;
    private boolean reactorEnabled = false;
    private int startupTicks = 0;
    private int injectionTimer = 0;
    private long magnetBufferEU = 0L;
    private double magneticFieldPercent = 0.0;
    private int blanketTemp = AMBIENT_TEMP;
    private double chamberPressurePercent = 0.0;
    private double gammaInstability = 0.0;
    private int lastPlasmaRate = 0;

    // Кэш структуры: паттерн даёт ровно один антиматерийный люк
    private MTEAntimatterHatch antimatterHatch;

    // diff-синхронизация с GUI клиента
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

    // ---------------- Геттеры ----------------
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

    // ---------------- Жизненный цикл структуры ----------------
    public void onStructureFormed() {
        java.util.List<MTEAntimatterHatch> hatches = controller
                .getAbilities(MTEAntimatterHatch.ANTIMATTER_HATCH_ABILITY);
        this.antimatterHatch = hatches.isEmpty() ? null : hatches.get(0);
    }

    public void onStructureInvalidated() {
        this.phase = ReactorPhase.OFFLINE;
        this.reactorEnabled = false;
        this.startupTicks = 0;
        this.magneticFieldPercent = 0.0;
        this.lastPlasmaRate = 0;
        this.antimatterHatch = null;
    }

    // ---------------- Управление ----------------
    public void setReactorEnabled(boolean enabled) {
        World world = controller.getWorld();
        if (world != null && world.isRemote) return;
        if (this.reactorEnabled == enabled) return;
        this.reactorEnabled = enabled;
        if (!enabled && phase != ReactorPhase.OFFLINE) {
            this.phase = ReactorPhase.EMERGENCY_VENT;
        }
        controller.markDirty();
    }

    public void triggerEmergencyVent() {
        World world = controller.getWorld();
        if (world != null && world.isRemote) return;
        if (phase == ReactorPhase.OFFLINE && !reactorEnabled) return;
        this.reactorEnabled = false;
        this.phase = ReactorPhase.EMERGENCY_VENT;
        this.startupTicks = 0;
        this.lastPlasmaRate = 0;
        controller.markDirty();
    }

    public BlockPos getCenterPos() {
        return controller.getPos().offset(controller.getFrontFacing().getOpposite(), AnnihilationStructure.CENTER);
    }

    // ---------------- Тиковая симуляция ----------------
    public void updateTick(IEnergyContainer energyContainers, IMultipleTankHandler inputs,
                           IMultipleTankHandler outputs) {
        World world = controller.getWorld();
        if (world == null || world.isRemote) return;

        // 1. Подпитка капсульного порта антиматерии (кэш, без getAbilities в тике)
        if (antimatterHatch != null) {
            antimatterHatch.tickCellContainment(energyContainers);
        }

        // 2. Подпитка резервного буфера магнитных катушек
        chargeMagnetBuffer(energyContainers);

        // 3. Управление магнитным полем
        if (reactorEnabled || (phase == ReactorPhase.STEADY_STATE && chamberPressurePercent > 5.0)) {
            if (consumeCoilEnergy(MAGNET_COIL_EU_PER_TICK)) {
                magneticFieldPercent = Math.min(100.0, magneticFieldPercent + 0.5);
            } else {
                magneticFieldPercent = Math.max(0.0, magneticFieldPercent - 2.5);
            }
        } else {
            magneticFieldPercent = Math.max(0.0, magneticFieldPercent - 0.5);
        }

        // 4. Криогеника: ЖИДКИЙ гелий охлаждает катушки; в простое не тратится
        boolean wantsCryo = phase != ReactorPhase.OFFLINE || blanketTemp > AMBIENT_TEMP + 50;
        boolean hasCryo = wantsCryo && consumeCryogen(inputs);
        blanketTemp = Math.max(AMBIENT_TEMP, blanketTemp - (hasCryo ? 18 : 2));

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
                    performAnnihilationPulse(inputs, outputs, hasCryo);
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

        // 6. Аварийные условия
        evaluateSafetyHazards(world);
    }

    private void performAnnihilationPulse(IMultipleTankHandler inputs, IMultipleTankHandler outputs,
                                          boolean hasCryo) {
        // Безопасный останов впрыска (п. 8.6 ТЗ)
        if (antimatterHatch == null || !antimatterHatch.hasChargedAntimatterCell()) {
            lastPlasmaRate = 0;
            phase = ReactorPhase.EMERGENCY_VENT;
            reactorEnabled = false;
            return;
        }

        // Рабочее тело: ГАЗООБРАЗНЫЙ гелий, 4000 mB за импульс
        Fluid gas = FluidRegistry.getFluid(FLUID_HELIUM_GAS);
        if (gas == null) {
            lastPlasmaRate = 0;
            chamberPressurePercent += 8.0;
            blanketTemp += 350;
            return;
        }
        FluidStack heliumReq = new FluidStack(gas, 4000);
        FluidStack drainedHelium = inputs != null ? inputs.drain(heliumReq, false) : null;
        if (drainedHelium == null || drainedHelium.amount < 4000) {
            lastPlasmaRate = 0;
            chamberPressurePercent += 8.0; // без рабочего тела тепло не снимается
            blanketTemp += 350;
            return;
        }

        // Тяжёлая мишень: расплав Свинца или Лития, 1000 mB
        boolean useLithium = false;
        FluidStack leadReq = Materials.Lead.getFluid(1000);
        FluidStack lithReq = Materials.Lithium.getFluid(1000);
        FluidStack drainedTarget = inputs.drain(leadReq, false);
        if (drainedTarget == null || drainedTarget.amount < 1000) {
            drainedTarget = inputs.drain(lithReq, false);
            if (drainedTarget == null || drainedTarget.amount < 1000) {
                lastPlasmaRate = 0;
                blanketTemp += 450;
                gammaInstability += 12.0;
                return;
            }
            useLithium = true;
        }

        // Расход: 1 mB антиматерии + рабочее тело + мишень
        if (!antimatterHatch.consumeAntimatter(1)) return;
        inputs.drain(heliumReq, true);
        inputs.drain(useLithium ? lithReq : leadReq, true);

        // Нагрев бланкета и выработка горячей плазмы Гелия
        blanketTemp += hasCryo ? 280 : 650;
        int plasmaOutMb = 4000;
        FluidStack hotPlasma = Materials.Helium.getPlasma(plasmaOutMb);
        int filled = outputs != null ? outputs.fill(hotPlasma, true) : 0;
        if (filled < plasmaOutMb) {
            chamberPressurePercent += ((plasmaOutMb - filled) / (double) plasmaOutMb) * 20.0;
        } else {
            chamberPressurePercent = Math.min(65.0, Math.max(25.0, chamberPressurePercent - 2.0));
        }
        lastPlasmaRate = filled / 20;

        // Шлак бланкета в Item Output Bus
        if (VTMaterials.SpentLeadBlanket != null && VTMaterials.TritiatedLithiumSlag != null) {
            ItemStack slag = OreDictUnifier.get(OrePrefix.dust,
                    useLithium ? VTMaterials.TritiatedLithiumSlag : VTMaterials.SpentLeadBlanket, 1);
            controller.exportSlagItem(slag);
        }
    }

    private void evaluateSafetyHazards(World world) {
        boolean activeReaction = (phase == ReactorPhase.STEADY_STATE) || (chamberPressurePercent > 15.0);
        if (activeReaction && magneticFieldPercent < 75.0) {
            gammaInstability += (75.0 - magneticFieldPercent) * 0.08;
        } else if (gammaInstability > 0.0) {
            gammaInstability = Math.max(0.0, gammaInstability - 0.25);
        }
        if (blanketTemp >= MELTDOWN_BLANKET_TEMP) {
            gammaInstability += 1.5;
            chamberPressurePercent += 1.2;
        }
        if (gammaInstability >= 100.0 || chamberPressurePercent >= 100.0) {
            triggerGammaExplosion(world);
        }
    }

    // ---------------- Гамма-взрыв: ЛОКАЛЬНЫЙ, без стирания мира ----------------
    private void triggerGammaExplosion(World world) {
        BlockPos center = getCenterPos();
        AnnihilationStructure.destroyCube(world, center, controller.getPos());

        world.createExplosion(null, center.getX() + 0.5, center.getY() + 0.5, center.getZ() + 0.5, 10.0F, false);

        // Локальная вспышка для свидетелей аварии, а не серверная вспышка коллапсара
        double flashSq = FLASH_RADIUS * FLASH_RADIUS;
        for (EntityPlayer player : world.playerEntities) {
            if (flashSq >= player.getDistanceSq(center) && player instanceof EntityPlayerMP) {
                VTNetworkHandler.NETWORK.sendTo(new PacketCollapsarFlash(), (EntityPlayerMP) player);
            }
        }

        carveCrater(world, center, CRATER_RADIUS);
    }

    /**
     * Кратер через прямую правку storage чанков + один SPacketChunkData на чанк.
     * Никаких ~58 000 setBlockState с флагом 2 (пакет на каждый блок).
     */
    private void carveCrater(World world, BlockPos center, int radius) {
        int rSq = radius * radius;
        BlockPos.MutableBlockPos mutPos = new BlockPos.MutableBlockPos();
        int cx0 = (center.getX() - radius) >> 4, cx1 = (center.getX() + radius) >> 4;
        int cz0 = (center.getZ() - radius) >> 4, cz1 = (center.getZ() + radius) >> 4;
        int yLo = Math.max(1, center.getY() - radius);
        int yHi = center.getY() + radius;

        for (int cx = cx0; cx <= cx1; cx++) {
            for (int cz = cz0; cz <= cz1; cz++) {
                if (!world.isBlockLoaded(mutPos.setPos(cx << 4, 64, cz << 4))) continue;
                Chunk chunk = world.getChunk(cx, cz);
                ExtendedBlockStorage[] storageArray = chunk.getBlockStorageArray();
                boolean modified = false;
                int bx = cx << 4, bz = cz << 4;

                for (int x = 0; x < 16; x++) {
                    int wx = bx + x;
                    int dx = wx - center.getX();
                    for (int z = 0; z < 16; z++) {
                        int wz = bz + z;
                        int dz = wz - center.getZ();
                        for (int y = yLo; y <= yHi; y++) {
                            int dy = y - center.getY();
                            double edgeNoise = 0.94 + world.rand.nextDouble() * 0.06;
                            if (dx * dx + dy * dy + dz * dz > rSq * edgeNoise) continue;

                            int s = y >> 4;
                            ExtendedBlockStorage storage = storageArray[s];
                            if (storage == Chunk.NULL_BLOCK_STORAGE || storage.isEmpty()) continue;

                            int ly = y & 15;
                            IBlockState state = storage.get(x, ly, z);
                            mutPos.setPos(wx, y, wz);
                            if (state.getBlock().isAir(state, world, mutPos)) continue;
                            if (state.getBlockHardness(world, mutPos) < 0) continue; // бедрок не трогаем
                            if (state.getBlock().hasTileEntity(state)) {
                                world.removeTileEntity(mutPos);
                            }
                            storage.set(x, ly, z, Blocks.AIR.getDefaultState());
                            modified = true;
                        }
                    }
                }

                if (modified) {
                    chunk.generateSkylightMap();
                    chunk.markDirty();
                    if (world instanceof WorldServer) {
                        PlayerChunkMapEntry entry = ((WorldServer) world).getPlayerChunkMap().getEntry(cx, cz);
                        if (entry != null) {
                            entry.sendPacket(new SPacketChunkData(chunk, 65535));
                        }
                    }
                }
            }
        }
    }

    // ---------------- Энергия и криогеника ----------------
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
        Fluid liquid = FluidRegistry.getFluid(FLUID_HELIUM_LIQUID);
        if (liquid == null) return false;
        FluidStack drained = inputs.drain(new FluidStack(liquid, 20), true);
        return drained != null && drained.amount >= 20;
    }

    /** Вызвать один раз при загрузке (preInit), чтобы не поймать тихий дисбаланс */
    public static void validateFluids(org.apache.logging.log4j.Logger logger) {
        if (FluidRegistry.getFluid(FLUID_HELIUM_LIQUID) == null) {
            logger.error("GTVoidTech: fluid '{}' not found — cooling of annihilation reactor disabled!",
                    FLUID_HELIUM_LIQUID);
        }
        if (FluidRegistry.getFluid(FLUID_HELIUM_GAS) == null) {
            logger.error("GTVoidTech: fluid '{}' not found — working fluid of annihilation reactor missing!",
                    FLUID_HELIUM_GAS);
        }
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
