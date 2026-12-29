package ricky.ceu.gtvoidtech.common.metatileentities.machines.collapsReactor;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;

import gregtech.api.GTValues;
import gregtech.api.capability.IEnergyContainer;
import gregtech.api.capability.IMultipleTankHandler;

import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.common.VTConfigHolder;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.entity.EntityCollapsarBlast;
import ricky.ceu.gtvoidtech.common.network.PacketCollapsarFlash;
import ricky.ceu.gtvoidtech.common.network.VTNetworkHandler;
import ricky.ceu.gtvoidtech.common.tileentity.TileEntityBlackHole;

public class CollapsarHandler {

    public static final int RADIUS = 15;
    public static final double CRITICAL_MASS_THRESHOLD = 100.0;
    public static final double MAX_SINGULARITY_MASS = 1000.0;
    public static final double SHIELD_FAILURE_MASS = 980.0;
    public static final long MAX_SHIELD_ENERGY = 10_000_000_000L;

    private final MetaTileEntityCollapsarReactor controller;

    private BlockPos blackHolePos = null;
    private BlockPos centerPos = null;
    private long shieldEnergyStored = 0L;
    private boolean shieldFullyCharged = false;
    private double massPercent = 0.0;
    private double criticalOverload = 0.0;
    private double shieldLoadPercent = 0.0;
    private boolean blackHoleSpawned = false;
    private boolean shieldActive = false;
    private boolean beamsActive = false;
    private long currentShieldDrain = 0L;

    /** true после аннигиляции: syncCenterEntity больше не ставит блок чёрной дыры */
    private boolean annihilated = false;

    // diff-синхронизация GUI клиента
    private long lastSyncedEnergy = -1L;
    private double lastSyncedMass = -1.0;
    private double lastSyncedOverload = -1.0;
    private boolean lastSyncedShield = false;
    private boolean lastSyncedBeams = false;
    private boolean lastSyncedCharged = false;
    private boolean lastSyncedSpawned = false;

    // diff-отправка состояния в TileEntityBlackHole (не дёргать TE каждый тик)
    private float lastPushedScale = -1.0F;
    private float lastPushedMass = -1.0F;
    private boolean lastPushedBeams = false;
    private boolean lastPushedShield = false;
    private boolean lastPushedSpawned = false;
    private int lastPushedFacing = -1;

    public CollapsarHandler(MetaTileEntityCollapsarReactor controller) {
        this.controller = controller;
    }

    // ---------------- Геттеры ----------------
    public long getShieldEnergyStored() {
        return shieldEnergyStored;
    }

    public boolean isShieldFullyCharged() {
        return shieldFullyCharged;
    }

    public double getMassPercent() {
        return massPercent;
    }

    public double getCriticalOverload() {
        return criticalOverload;
    }

    public double getShieldLoadPercent() {
        return shieldLoadPercent;
    }

    public boolean isBlackHoleSpawned() {
        return blackHoleSpawned;
    }

    public boolean isShieldActive() {
        return shieldActive;
    }

    public boolean isBeamsActive() {
        return beamsActive;
    }

    public long getCurrentShieldDrain() {
        return currentShieldDrain;
    }

    public BlockPos getCenterPos() {
        if (centerPos == null) {
            centerPos = controller.getPos().offset(controller.getFrontFacing().getOpposite(), RADIUS);
        }
        return centerPos;
    }

    // ---------------- Жизненный цикл ----------------
    public void onStructureFormed() {
        this.annihilated = false;
        this.centerPos = null; // пересчитать под текущий facing
        syncCenterEntity();
    }

    public void onStructureInvalidated() {
        removeCenterBlock();
        this.shieldActive = false;
        this.beamsActive = false;
        this.centerPos = null;
    }

    public void removeCenterBlock() {
        World world = controller.getWorld();
        if (world != null && !world.isRemote) {
            BlockPos target = (blackHolePos != null) ? blackHolePos : getCenterPos();
            if (world.getBlockState(target).getBlock() == VTMetaBlocks.BLACK_HOLE_BLOCK) {
                world.setBlockState(target, Blocks.AIR.getDefaultState(), 3);
            }
        }
        this.blackHolePos = null;
    }

    // ---------------- Тиковая физика ----------------
    public void updateTick(IEnergyContainer energyContainers, IMultipleTankHandler inputs,
                           IMultipleTankHandler outputs, boolean hasUIVTier) {
        World world = controller.getWorld();
        if (world == null || world.isRemote) return;

        // 1. Расчёт текущего потребления щита
        this.shieldLoadPercent = blackHoleSpawned ? ((massPercent / MAX_SINGULARITY_MASS) * 100.0) : 0.0;
        long requiredEU;
        if (!blackHoleSpawned) {
            requiredEU = GTValues.V[GTValues.UIV] / 4L;
        } else {
            double loadRatio = Math.max(0.05, this.shieldLoadPercent / 100.0);
            long maxShieldEU = GTValues.V[GTValues.UIV] * 16L;
            requiredEU = (long) (maxShieldEU * Math.pow(loadRatio, 1.8));
        }
        this.currentShieldDrain = requiredEU;

        // 2. Работа ЭМ-щита и буфера
        boolean isShieldOverloaded = massPercent >= SHIELD_FAILURE_MASS;
        if (!isShieldOverloaded) {
            long storedInHatches = (hasUIVTier && energyContainers != null) ? energyContainers.getEnergyStored() : 0L;
            if (storedInHatches >= requiredEU) {
                energyContainers.removeEnergy(requiredEU);
                this.shieldActive = true;
                long leftInHatches = energyContainers.getEnergyStored();
                if (leftInHatches > 0L && MAX_SHIELD_ENERGY > shieldEnergyStored) {
                    long space = MAX_SHIELD_ENERGY - shieldEnergyStored;
                    long toTransfer = Math.min(space, leftInHatches);
                    energyContainers.removeEnergy(toTransfer);
                    shieldEnergyStored = Math.min(MAX_SHIELD_ENERGY, shieldEnergyStored + toTransfer);
                }
            } else {
                if (storedInHatches > 0L && energyContainers != null) {
                    energyContainers.removeEnergy(storedInHatches);
                }
                long deficit = requiredEU - storedInHatches;
                if (shieldEnergyStored >= deficit) {
                    shieldEnergyStored -= deficit;
                    this.shieldActive = true;
                } else {
                    shieldEnergyStored = 0L;
                    this.shieldActive = false;
                }
            }
        } else {
            this.shieldActive = false;
        }

        shieldEnergyStored = Math.max(0L, Math.min(MAX_SHIELD_ENERGY, shieldEnergyStored));
        if (shieldEnergyStored >= MAX_SHIELD_ENERGY) {
            this.shieldFullyCharged = true;
        } else if (shieldEnergyStored == 0L) {
            this.shieldFullyCharged = false;
        }

        // 3. Поглощение топлива (только после 100% зарядки щита)
        boolean hasFluid = hasAnyInputFluid(inputs);
        this.beamsActive = shieldFullyCharged && shieldActive && hasFluid;
        double lastFeedGain = 0.0;
        boolean isFeeding = false;
        if (this.beamsActive) {
            lastFeedGain = consumeAllInputFluids(inputs);
            isFeeding = lastFeedGain > 0.0;
        }

        // 4. Рождение чёрной дыры
        if (!blackHoleSpawned && massPercent >= CRITICAL_MASS_THRESHOLD) {
            blackHoleSpawned = true;
        }

        // 5. Испарение в Антиматерию, перегрузка и гравитация
        if (blackHoleSpawned) {
            processSingularityPhysics(outputs, isFeeding, lastFeedGain);
            if (annihilated) return; // контроллер уничтожен: дальше ничего не трогаем
            applySingularityGravity(world, getCenterPos());
        } else if (!isFeeding && massPercent > 0.0) {
            massPercent = Math.max(0.0, massPercent - 0.005);
        }

        syncCenterEntity();
    }

    private boolean hasAnyInputFluid(IMultipleTankHandler inputs) {
        if (inputs == null) return false;
        for (IFluidTank tank : inputs) {
            FluidStack stack = tank.getFluid();
            if (stack != null && stack.amount > 0) return true;
        }
        return false;
    }

    private double consumeAllInputFluids(IMultipleTankHandler inputs) {
        if (inputs == null) return 0.0;
        double totalGain = 0.0;
        for (IFluidTank tank : inputs) {
            FluidStack stack = tank.getFluid();
            if (stack != null && stack.amount > 0) {
                FluidStack drained = tank.drain(stack.amount, true);
                if (drained != null && drained.amount > 0) {
                    boolean isPlasma = drained.getFluid().isGaseous() && drained.getFluid().getTemperature() >= 10000;
                    double buckets = drained.amount / 1000.0;
                    double rateBonus = 1.0 + Math.max(0.0, (buckets - 1.0) * 0.15);
                    double massGain = buckets * rateBonus * (isPlasma ? 0.02 : 0.006);
                    massPercent += massGain;
                    totalGain += massGain;
                }
            }
        }
        return totalGain;
    }

    private boolean hasOutputSpace(IMultipleTankHandler outputs) {
        if (outputs == null) return false;
        for (IFluidTank tank : outputs) {
            if (tank.getCapacity() > tank.getFluidAmount()) return true;
        }
        return false;
    }

    private void processSingularityPhysics(IMultipleTankHandler outputs, boolean isFeeding, double feedGain) {
        double massFactor = Math.max(1.0, massPercent / 100.0);
        boolean outputHasSpace = hasOutputSpace(outputs);
        double evapRate = shieldActive ? (0.003 * massFactor) : (0.008 * massFactor);
        int antimatterOutputMb = (int) Math.max(10, Math.round(evapRate * (shieldActive ? 3000 : 12000)));

        if (!shieldActive) {
            criticalOverload += 0.65 * massFactor + (isFeeding ? feedGain * 2.0 : 0.0);
        } else if (!isFeeding && outputHasSpace) {
            massPercent = Math.max(0.0, massPercent - evapRate);
            if (VTMaterials.Antimatter != null && outputs != null) {
                outputs.fill(VTMaterials.Antimatter.getPlasma(antimatterOutputMb), true);
            }
            if (criticalOverload > 0.0) {
                criticalOverload = Math.max(0.0, criticalOverload - 0.5);
            }
        } else if (!outputHasSpace) {
            criticalOverload += 0.25 * massFactor + (isFeeding ? feedGain * 1.5 : 0.0);
        }

        if (criticalOverload >= 100.0) {
            triggerThermonuclearAnnihilation();
            return;
        }
        if (0.01 >= massPercent) {
            massPercent = 0.0;
            criticalOverload = 0.0;
            blackHoleSpawned = false;
        }
    }

    private void triggerThermonuclearAnnihilation() {
        World world = controller.getWorld();
        if (world == null) return;

        this.annihilated = true;

        BlockPos center = getCenterPos();
        if (blackHolePos != null) {
            world.removeTileEntity(blackHolePos);
            world.setBlockState(blackHolePos, Blocks.AIR.getDefaultState(), 3);
        }
        world.removeTileEntity(center);
        world.setBlockState(center, Blocks.AIR.getDefaultState(), 3);
        this.blackHolePos = null;
        this.blackHoleSpawned = false;

        CollapsarStructure.destroySphere(world, center, controller.getPos(), RADIUS);

        // Вспышка накрывает ровно область взрыва: радиус = радиусу аннигиляции из конфига
        double flashRadius = VTConfigHolder.collapsar.blastChunkRadius * 16.0;
        double flashRadiusSq = flashRadius * flashRadius;
        for (EntityPlayer player : world.playerEntities) {
            if (flashRadiusSq >= player.getDistanceSq(center) && player instanceof EntityPlayerMP) {
                VTNetworkHandler.NETWORK.sendTo(new PacketCollapsarFlash(), (EntityPlayerMP) player);
            }
        }

        world.spawnEntity(
                new EntityCollapsarBlast(world, center.getX() + 0.5, center.getY() + 0.5, center.getZ() + 0.5));
    }

    private void applySingularityGravity(World world, BlockPos center) {
        double massFactor = Math.max(1.0, massPercent / 100.0);
        double maxR = Math.min(RADIUS * 1.5, 8.0 + massFactor * 1.6);
        double maxDistSq = maxR * maxR;
        AxisAlignedBB chamberBox = new AxisAlignedBB(center).grow(maxR);
        List<Entity> entities = world.getEntitiesWithinAABB(Entity.class, chamberBox);
        double cx = center.getX() + 0.5;
        double cy = center.getY() + 0.5;
        double cz = center.getZ() + 0.5;

        for (Entity entity : entities) {
            if (entity instanceof EntityPlayer && ((EntityPlayer) entity).isCreative()) continue;
            double dx = cx - entity.posX;
            double dy = cy - (entity.posY + entity.height * 0.5);
            double dz = cz - entity.posZ;
            double distSq = dx * dx + dy * dy + dz * dz;
            if (distSq > 0.1 && maxDistSq > distSq) {
                double dist = Math.sqrt(distSq);
                double pull = (0.045 * massFactor) / Math.max(0.8, dist * 0.25);
                entity.addVelocity((dx / dist) * pull, (dy / dist) * pull, (dz / dist) * pull);
                entity.velocityChanged = true;
                double horizonR = 1.6 + (massFactor - 1.0) * 0.45;
                if (horizonR > dist && entity instanceof EntityLivingBase) {
                    entity.attackEntityFrom(DamageSource.OUT_OF_WORLD, 25.0F * (float) massFactor);
                }
            }
        }
    }

    // ---------------- Синхронизация TileEntityBlackHole ----------------
    public void syncCenterEntity() {
        if (annihilated) return;
        World world = controller.getWorld();
        if (world == null || world.isRemote) return;

        BlockPos center = getCenterPos();
        boolean placedNow = false;
        if (world.getBlockState(center).getBlock() != VTMetaBlocks.BLACK_HOLE_BLOCK) {
            world.setBlockState(center, VTMetaBlocks.BLACK_HOLE_BLOCK.getDefaultState(), 3);
            this.blackHolePos = center;
            placedNow = true;
        }

        float scale = blackHoleSpawned ? (0.45F + (float) Math.max(0.0, (massPercent - 100.0) / 400.0) * 1.65F) : 0.0F;
        // Ключи с округлением: не дёргаем TE из-за микроскопических изменений массы
        float scaleKey = Math.round(scale * 100.0F) / 100.0F;
        float massKey = (float) (Math.round(massPercent * 10.0) / 10.0);
        int facingKey = controller.getFrontFacing().getIndex();

        if (!placedNow && scaleKey == lastPushedScale && massKey == lastPushedMass && beamsActive == lastPushedBeams &&
                shieldActive == lastPushedShield && blackHoleSpawned == lastPushedSpawned &&
                facingKey == lastPushedFacing) {
            return; // состояние не изменилось — TE не трогаем
        }

        TileEntity te = world.getTileEntity(center);
        if (te instanceof TileEntityBlackHole) {
            ((TileEntityBlackHole) te).updateReactorState(scale, (float) massPercent, beamsActive,
                    shieldActive, blackHoleSpawned, controller.getFrontFacing());
            lastPushedScale = scaleKey;
            lastPushedMass = massKey;
            lastPushedBeams = beamsActive;
            lastPushedShield = shieldActive;
            lastPushedSpawned = blackHoleSpawned;
            lastPushedFacing = facingKey;
        }
    }

    // ---------------- Синхронизация с клиентом и NBT ----------------
    public boolean needsSync() {
        return lastSyncedEnergy != shieldEnergyStored || Math.abs(lastSyncedMass - massPercent) >= 0.01 ||
                Math.abs(lastSyncedOverload - criticalOverload) >= 0.1 || lastSyncedShield != shieldActive ||
                lastSyncedBeams != beamsActive || lastSyncedCharged != shieldFullyCharged ||
                lastSyncedSpawned != blackHoleSpawned;
    }

    public void markSynced() {
        lastSyncedEnergy = shieldEnergyStored;
        lastSyncedMass = massPercent;
        lastSyncedOverload = criticalOverload;
        lastSyncedShield = shieldActive;
        lastSyncedBeams = beamsActive;
        lastSyncedCharged = shieldFullyCharged;
        lastSyncedSpawned = blackHoleSpawned;
    }

    public void writeSyncData(PacketBuffer buf) {
        buf.writeLong(shieldEnergyStored);
        buf.writeBoolean(shieldFullyCharged);
        buf.writeDouble(massPercent);
        buf.writeDouble(criticalOverload);
        buf.writeDouble(shieldLoadPercent);
        buf.writeBoolean(blackHoleSpawned);
        buf.writeBoolean(shieldActive);
        buf.writeBoolean(beamsActive);
        buf.writeLong(currentShieldDrain);
    }

    public void readSyncData(PacketBuffer buf) {
        this.shieldEnergyStored = buf.readLong();
        this.shieldFullyCharged = buf.readBoolean();
        this.massPercent = buf.readDouble();
        this.criticalOverload = buf.readDouble();
        this.shieldLoadPercent = buf.readDouble();
        this.blackHoleSpawned = buf.readBoolean();
        this.shieldActive = buf.readBoolean();
        this.beamsActive = buf.readBoolean();
        this.currentShieldDrain = buf.readLong();
    }

    public void writeToNBT(NBTTagCompound data) {
        if (blackHolePos != null) {
            data.setLong("BlackHolePos", blackHolePos.toLong());
        }
        data.setLong("ShieldEnergy", shieldEnergyStored);
        data.setBoolean("ShieldFullyCharged", shieldFullyCharged);
        data.setDouble("MassPercent", massPercent);
        data.setDouble("CriticalOverload", criticalOverload);
        data.setBoolean("BlackHoleSpawned", blackHoleSpawned);
        data.setBoolean("ShieldActive", shieldActive);
        data.setBoolean("BeamsActive", beamsActive);
    }

    public void readFromNBT(NBTTagCompound data) {
        if (data.hasKey("BlackHolePos")) {
            this.blackHolePos = BlockPos.fromLong(data.getLong("BlackHolePos"));
        }
        this.shieldEnergyStored = data.getLong("ShieldEnergy");
        this.shieldFullyCharged = data.getBoolean("ShieldFullyCharged");
        this.massPercent = data.getDouble("MassPercent");
        this.shieldLoadPercent = (this.massPercent / MAX_SINGULARITY_MASS) * 100.0;
        this.criticalOverload = data.getDouble("CriticalOverload");
        this.blackHoleSpawned = data.getBoolean("BlackHoleSpawned");
        this.shieldActive = data.getBoolean("ShieldActive");
        this.beamsActive = data.getBoolean("BeamsActive");
    }
}
