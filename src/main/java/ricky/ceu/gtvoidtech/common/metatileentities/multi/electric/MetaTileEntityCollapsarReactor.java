package ricky.ceu.gtvoidtech.common.metatileentities.multi.electric;

import java.util.List;

import javax.annotation.Nonnull;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import gregtech.api.GTValues;
import gregtech.api.capability.IMultipleTankHandler;
import gregtech.api.capability.impl.EnergyContainerList;
import gregtech.api.capability.impl.FluidTankList;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.metatileentity.multiblock.MultiblockWithDisplayBase;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.pattern.PatternMatchContext;
import gregtech.api.util.RelativeDirection;
import gregtech.api.util.TextFormattingUtil;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;
import gregtech.common.blocks.BlockFusionCasing;
import gregtech.common.blocks.MetaBlocks;

import codechicken.lib.render.CCRenderState;
import codechicken.lib.render.pipeline.IVertexOperation;
import codechicken.lib.vec.Matrix4;
import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.entity.EntityCollapsarBlast;
import ricky.ceu.gtvoidtech.common.network.PacketCollapsarFlash;
import ricky.ceu.gtvoidtech.common.network.VTNetworkHandler;
import ricky.ceu.gtvoidtech.common.tileentity.TileEntityBlackHole;

public class MetaTileEntityCollapsarReactor extends MultiblockWithDisplayBase {

    private static final int RADIUS = 15;
    private static final double CRITICAL_MASS_THRESHOLD = 100.0; // 100% для рождения ЧД
    private static final double MAX_SINGULARITY_MASS = 1000.0;   // 1000% — абсолютный предел (100% нагрузки на щит)
    private static final double SHIELD_FAILURE_MASS = 980.0;     // 98% нагрузки — щит выходит из строя

    // Емкость внутреннего конденсатора электромагнитного щита (10 миллиардов EU)
    private static final long MAX_SHIELD_ENERGY = 10_000_000_000L;

    private BlockPos blackHolePos = null;
    private EnergyContainerList inputEnergyContainers;
    private IMultipleTankHandler inputFluidInventory;
    private IMultipleTankHandler outputFluidInventory;

    private long shieldEnergyStored = 0L;          // Текущий заряд хранилища щита (EU)
    private boolean shieldFullyCharged = false;    // Флаг: буфер был заряжен на 100% (разблокирует подачу топлива)
    private double massPercent = 0.0;
    private double criticalOverload = 0.0;
    private double shieldLoadPercent = 0.0;
    private boolean blackHoleSpawned = false;
    private boolean shieldActive = false;
    private boolean beamsActive = false;
    private long currentShieldDrain = 0L;

    public MetaTileEntityCollapsarReactor(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId);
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
        this.inputEnergyContainers = new EnergyContainerList(getAbilities(MultiblockAbility.INPUT_ENERGY));
        this.inputFluidInventory = new FluidTankList(true, getAbilities(MultiblockAbility.IMPORT_FLUIDS));
        this.outputFluidInventory = new FluidTankList(false, getAbilities(MultiblockAbility.EXPORT_FLUIDS));
    }

    @Override
    protected void formStructure(PatternMatchContext context) {
        super.formStructure(context);
        initializeAbilities();
        syncCenterEntity();
    }

    @Override
    public void invalidateStructure() {
        removeCenterBlock();
        this.shieldActive = false;
        this.beamsActive = false;
        super.invalidateStructure();
    }

    @Override
    public void onRemoval() {
        removeCenterBlock();
        super.onRemoval();
    }

    private void removeCenterBlock() {
        if (getWorld() != null && !getWorld().isRemote) {
            BlockPos target = (blackHolePos != null) ? blackHolePos : getCenterPos();
            if (getWorld().getBlockState(target).getBlock() == VTMetaBlocks.BLACK_HOLE_BLOCK) {
                getWorld().setBlockState(target, Blocks.AIR.getDefaultState(), 3);
            }
        }
        this.blackHolePos = null;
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

    private boolean hasAtLeastUIVHatch() {
        List<gregtech.api.capability.IEnergyContainer> hatches = getAbilities(MultiblockAbility.INPUT_ENERGY);
        if (hatches == null || hatches.isEmpty()) return false;

        for (gregtech.api.capability.IEnergyContainer container : hatches) {
            if (container.getInputVoltage() >= GTValues.V[GTValues.UIV]) {
                return true;
            }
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

        // 1. Расчёт текущего потребления щита
        this.shieldLoadPercent = blackHoleSpawned ? ((massPercent / MAX_SINGULARITY_MASS) * 100.0) : 0.0;

        long requiredEU;
        if (!blackHoleSpawned) {
            requiredEU = GTValues.V[GTValues.UIV] / 4L; // 8,388,608 EU/t в режиме ожидания
        } else {
            double loadRatio = Math.max(0.05, this.shieldLoadPercent / 100.0);
            long maxShieldEU = GTValues.V[GTValues.UIV] * 16L;
            requiredEU = (long) (maxShieldEU * Math.pow(loadRatio, 1.8));
        }
        this.currentShieldDrain = requiredEU;

        // 2. Работа ЭМ-щита и зарядка/разрядка внутреннего буфера
        boolean hasUIVTier = hasAtLeastUIVHatch();
        boolean isShieldOverloaded = massPercent >= SHIELD_FAILURE_MASS;

        if (!isShieldOverloaded) {
            long storedInHatches = (hasUIVTier && inputEnergyContainers != null) ?
                    inputEnergyContainers.getEnergyStored() : 0L;

            if (storedInHatches >= requiredEU) {
                // В люках достаточно энергии — списываем на работу щита
                inputEnergyContainers.removeEnergy(requiredEU);
                this.shieldActive = true;

                // Оставшуюся в люках энергию перекачиваем в буфер щита
                long leftInHatches = inputEnergyContainers.getEnergyStored();
                if (leftInHatches > 0L && MAX_SHIELD_ENERGY > shieldEnergyStored) {
                    long space = MAX_SHIELD_ENERGY - shieldEnergyStored;
                    long toTransfer = Math.min(space, leftInHatches);
                    inputEnergyContainers.removeEnergy(toTransfer);
                    shieldEnergyStored = Math.min(MAX_SHIELD_ENERGY, shieldEnergyStored + toTransfer);
                }
            } else {
                // В люках меньше requiredEU (или нет подачи): забираем остаток из люков и добираем из буфера щита
                if (storedInHatches > 0L && inputEnergyContainers != null) {
                    inputEnergyContainers.removeEnergy(storedInHatches);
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

        // Жёсткая страховка от отрицательных значений и переполнения
        shieldEnergyStored = Math.max(0L, Math.min(MAX_SHIELD_ENERGY, shieldEnergyStored));

        if (shieldEnergyStored >= MAX_SHIELD_ENERGY) {
            this.shieldFullyCharged = true;
        } else if (shieldEnergyStored == 0L) {
            this.shieldFullyCharged = false;
        }

        // 3. Подача топлива разрешена ТОЛЬКО после полной зарядки буфера щита на 100%
        boolean hasFluid = hasAnyInputFluid();
        this.beamsActive = shieldFullyCharged && shieldActive && hasFluid;

        double lastFeedGain = 0.0;
        boolean isFeeding = false;
        if (this.beamsActive) {
            lastFeedGain = consumeAllInputFluids();
            isFeeding = lastFeedGain > 0.0;
        }

        // 4. Рождение чёрной дыры при достижении 100% массы
        if (!blackHoleSpawned && massPercent >= CRITICAL_MASS_THRESHOLD) {
            blackHoleSpawned = true;
        }

        // 5. Физика активной чёрной дыры или остывание до рождения
        if (blackHoleSpawned) {
            processSingularityPhysics(isFeeding, lastFeedGain);
            applySingularityGravity(getCenterPos());
        } else {
            if (!isFeeding && massPercent > 0.0) {
                massPercent = Math.max(0.0, massPercent - 0.005);
            }
        }

        syncCenterEntity();
    }

    private boolean hasAnyInputFluid() {
        if (inputFluidInventory == null) return false;
        for (IFluidTank tank : inputFluidInventory) {
            FluidStack stack = tank.getFluid();
            if (stack != null && stack.amount > 0) {
                return true;
            }
        }
        return false;
    }

    private double consumeAllInputFluids() {
        if (inputFluidInventory == null) return 0.0;
        double totalGain = 0.0;
        for (IFluidTank tank : inputFluidInventory) {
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

    private boolean hasOutputSpace() {
        if (outputFluidInventory == null) return false;
        for (IFluidTank tank : outputFluidInventory) {
            if (tank.getCapacity() > tank.getFluidAmount()) {
                return true;
            }
        }
        return false;
    }

    private void processSingularityPhysics(boolean isFeeding, double feedGain) {
        double massFactor = Math.max(1.0, massPercent / 100.0);
        boolean outputHasSpace = hasOutputSpace();
        double evapRate = shieldActive ? (0.003 * massFactor) : (0.008 * massFactor);
        int antimatterOutputMb = (int) Math.max(10, Math.round(evapRate * (shieldActive ? 3000 : 12000)));
        // Если щит отключился при активной чёрной дыре — она теряет удержание и начинает стремительно перегружаться!
        if (!shieldActive) {
            criticalOverload += 0.65 * massFactor + (isFeeding ? feedGain * 2.0 : 0.0);
        } else if (!isFeeding && outputHasSpace) {
            // Штатное стабильное испарение в плазму Антиматерии
            massPercent = Math.max(0.0, massPercent - evapRate);
            if (VTMaterials.Antimatter != null) {
                FluidStack antimatterStack = VTMaterials.Antimatter.getPlasma(antimatterOutputMb);
                outputFluidInventory.fill(antimatterStack, true);
            }
            if (criticalOverload > 0.0) {
                criticalOverload = Math.max(0.0, criticalOverload - 0.5);
            }
        } else if (!outputHasSpace) {
            // Забиты выходные люки
            double overloadStep = 0.25 * massFactor + (isFeeding ? feedGain * 1.5 : 0.0);
            criticalOverload += overloadStep;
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
        BlockPos center = getCenterPos();
        EnumFacing front = getFrontFacing();
        if (blackHolePos != null) {
            getWorld().removeTileEntity(blackHolePos);
            getWorld().setBlockState(blackHolePos, Blocks.AIR.getDefaultState(), 3);
        }
        getWorld().removeTileEntity(center);
        getWorld().setBlockState(center, Blocks.AIR.getDefaultState(), 3);
        this.blackHolePos = null;
        this.blackHoleSpawned = false;
        destroyReactorStructure(center, front);

        // 3. Отправляем белую вспышку игрокам в радиусе 64 чанков (1024 блока)
        double blastRadius = 64.0 * 16.0;
        for (EntityPlayer player : getWorld().playerEntities) {
            if (blastRadius * blastRadius >= player.getDistanceSq(center) && player instanceof EntityPlayerMP) {
                VTNetworkHandler.NETWORK.sendTo(new PacketCollapsarFlash(), (EntityPlayerMP) player);
            }
        }
        getWorld().spawnEntity(new EntityCollapsarBlast(
                getWorld(),
                center.getX() + 0.5,
                center.getY() + 0.5,
                center.getZ() + 0.5));
    }

    private void destroyReactorStructure(BlockPos center, EnumFacing front) {
        BlockPos.MutableBlockPos mutPos = new BlockPos.MutableBlockPos();
        for (int dx = -RADIUS - 1; RADIUS + 1 >= dx; dx++) {
            for (int dy = -RADIUS - 1; RADIUS + 1 >= dy; dy++) {
                for (int dz = -RADIUS - 1; RADIUS + 1 >= dz; dz++) {
                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (RADIUS + 1.5 >= dist && dist >= RADIUS - 2.5) {
                        mutPos.setPos(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                        if (!getWorld().isAirBlock(mutPos)) {
                            getWorld().setBlockState(mutPos, Blocks.AIR.getDefaultState(), 2);
                        }
                    }
                }
            }
        }
        getWorld().setBlockState(getPos(), Blocks.AIR.getDefaultState(), 3);
    }

    private void applySingularityGravity(BlockPos center) {
        double massFactor = Math.max(1.0, massPercent / 100.0);
        double maxR = Math.min(RADIUS * 1.5, 8.0 + massFactor * 1.6);
        double maxDistSq = maxR * maxR;
        AxisAlignedBB chamberBox = new AxisAlignedBB(center).grow(maxR);
        List<Entity> entities = getWorld().getEntitiesWithinAABB(Entity.class, chamberBox);
        double cx = center.getX() + 0.5;
        double cy = center.getY() + 0.5;
        double cz = center.getZ() + 0.5;
        for (Entity entity : entities) {
            if (entity instanceof EntityPlayer && ((EntityPlayer) entity).isCreative()) {
                continue;
            }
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

    private void syncCenterEntity() {
        BlockPos centerPos = getCenterPos();
        if (getWorld().getBlockState(centerPos).getBlock() != VTMetaBlocks.BLACK_HOLE_BLOCK) {
            getWorld().setBlockState(centerPos, VTMetaBlocks.BLACK_HOLE_BLOCK.getDefaultState(), 3);
            this.blackHolePos = centerPos;
        }
        TileEntity te = getWorld().getTileEntity(centerPos);
        if (te instanceof TileEntityBlackHole) {
            TileEntityBlackHole blackHole = (TileEntityBlackHole) te;
            float scale = blackHoleSpawned ? (0.45F + (float) Math.max(0.0, (massPercent - 100.0) / 400.0) * 1.65F) :
                    0.0F;
            blackHole.updateReactorState(scale, (float) massPercent, beamsActive, shieldActive, blackHoleSpawned,
                    getFrontFacing());
        }
    }

    private BlockPos getCenterPos() {
        return getPos().offset(getFrontFacing().getOpposite(), RADIUS);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);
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
        return data;
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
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

    @Override
    protected void addDisplayText(List textList) {
        super.addDisplayText(textList);
        if (isStructureFormed()) {
            // 1. Заряд хранилища щита (EU и %)
            double chargePercent = (shieldEnergyStored / (double) MAX_SHIELD_ENERGY) * 100.0;
            TextFormatting chargeColor = shieldFullyCharged ? TextFormatting.GREEN : TextFormatting.YELLOW;
            textList.add(new TextComponentTranslation("gtvoidtech.multiblock.collapsar.shield_buffer",
                    TextFormattingUtil.formatNumbers(shieldEnergyStored),
                    TextFormattingUtil.formatNumbers(MAX_SHIELD_ENERGY),
                    String.format("%.1f", chargePercent) + "%")
                            .setStyle(new Style().setColor(chargeColor)));
            // 2. Статус ЭМ-щита (всегда виден, даже до рождения чёрной дыры)
            if (massPercent >= SHIELD_FAILURE_MASS) {
                textList.add(new TextComponentTranslation("gtvoidtech.multiblock.collapsar.shield_broken")
                        .setStyle(new Style().setColor(TextFormatting.DARK_RED)));
            } else {
                TextFormatting shieldColor = shieldActive ? TextFormatting.GREEN : TextFormatting.RED;
                String shieldKey = shieldActive ? "gtvoidtech.multiblock.collapsar.shield_on" :
                        "gtvoidtech.multiblock.collapsar.shield_off";
                textList.add(
                        new TextComponentTranslation(shieldKey, TextFormattingUtil.formatNumbers(currentShieldDrain))
                                .setStyle(new Style().setColor(shieldColor)));
            }
            // 3. Предупреждение о необходимости 100% зарядки перед подачей топлива
            if (!shieldFullyCharged) {
                textList.add(new TextComponentTranslation("gtvoidtech.multiblock.collapsar.fuel_locked")
                        .setStyle(new Style().setColor(TextFormatting.GOLD)));
            }
            // 4. Показатель "Масса" (%)
            TextFormatting massColor = blackHoleSpawned ? TextFormatting.AQUA : TextFormatting.YELLOW;
            textList.add(new TextComponentTranslation("gtvoidtech.multiblock.collapsar.mass_percent",
                    String.format("%.2f", massPercent) + "%")
                            .setStyle(new Style().setColor(massColor)));
            // 5. Нагрузка на щит (%)
            if (blackHoleSpawned) {
                TextFormatting loadColor = shieldLoadPercent >= 98.0 ? TextFormatting.DARK_RED :
                        (shieldLoadPercent >= 75.0 ? TextFormatting.GOLD : TextFormatting.GREEN);
                textList.add(new TextComponentTranslation("gtvoidtech.multiblock.collapsar.shield_load",
                        String.format("%.1f", shieldLoadPercent) + "%")
                                .setStyle(new Style().setColor(loadColor)));
            }
            // 6. Показатель "Красный" (Критическая перегрузка)
            textList.add(new TextComponentTranslation("gtvoidtech.multiblock.collapsar.critical_red",
                    String.format("%.1f", criticalOverload) + "%")
                            .setStyle(new Style().setColor(TextFormatting.RED)));
        }
    }

    @Nonnull
    @Override
    protected BlockPattern createStructurePattern() {
        int size = RADIUS * 2 + 1;
        int center = RADIUS;
        String[][] aisles = new String[size][size];
        for (int z = 0; z < size; z++) {
            for (int y = 0; y < size; y++) {
                StringBuilder row = new StringBuilder();
                for (int x = 0; x < size; x++) {
                    if (z == 0 && y == center && x == center) {
                        row.append('S');
                        continue;
                    }
                    boolean isLeftHatch = (x == 0 && y == center && z == center);
                    boolean isRightHatch = (x == size - 1 && y == center && z == center);
                    boolean isBackHatch = (x == center && y == center && z == size - 1);
                    if (isLeftHatch || isRightHatch || isBackHatch) {
                        row.append('F');
                        continue;
                    }
                    double dist = Math.sqrt(
                            Math.pow(x - center, 2) +
                                    Math.pow(y - center, 2) +
                                    Math.pow(z - center, 2));
                    if (RADIUS + 0.35 >= dist && dist >= RADIUS - 1.65) {
                        boolean isMainRib = (x == center || z == center);
                        boolean isEquatorialWindow = 2 >= Math.abs(y - center) && !isMainRib;
                        boolean isPolarWindow = Math.abs(y - center) >= RADIUS - 2 &&
                                4.5 >= Math.hypot(x - center, z - center);
                        if (isEquatorialWindow || isPolarWindow) {
                            row.append('G');
                        } else if (dist > RADIUS - 0.8) {
                            row.append('C');
                        } else {
                            row.append('K');
                        }
                    } else {
                        row.append(' ');
                    }
                }
                aisles[z][y] = row.toString();
            }
        }
        FactoryBlockPattern pattern = FactoryBlockPattern.start(RelativeDirection.LEFT, RelativeDirection.UP,
                RelativeDirection.FRONT);
        for (String[] aisle : aisles) {
            pattern.aisle(aisle);
        }
        return pattern
                .where('S', selfPredicate())
                .where('F', abilities(MultiblockAbility.IMPORT_FLUIDS, MultiblockAbility.EXPORT_FLUIDS))
                .where('C', states(getCasingState())
                        .or(abilities(MultiblockAbility.INPUT_ENERGY).setMaxGlobalLimited(2).setMinGlobalLimited(1)))
                .where('K', states(getCoilState()))
                .where('G', states(getGlassState()))
                .where(' ', any())
                .build();
    }

    protected IBlockState getCasingState() {
        return MetaBlocks.FUSION_CASING.getState(BlockFusionCasing.CasingType.FUSION_CASING_MK3);
    }

    protected IBlockState getCoilState() {
        return MetaBlocks.FUSION_CASING.getState(BlockFusionCasing.CasingType.FUSION_COIL);
    }

    protected IBlockState getGlassState() {
        return MetaBlocks.TRANSPARENT_CASING.getDefaultState();
    }

    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart sourcePart) {
        return Textures.FUSION_TEXTURE;
    }

    @Override
    public void renderMetaTileEntity(CCRenderState renderState, Matrix4 translation, IVertexOperation[] pipeline) {
        super.renderMetaTileEntity(renderState, translation, pipeline);
        Textures.MULTIBLOCK_WORKABLE_OVERLAY.renderOrientedState(renderState, translation, pipeline, getFrontFacing(),
                beamsActive || blackHoleSpawned, beamsActive);
    }
}
