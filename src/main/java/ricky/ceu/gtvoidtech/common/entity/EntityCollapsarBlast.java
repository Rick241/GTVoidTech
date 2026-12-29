package ricky.ceu.gtvoidtech.common.entity;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.SPacketChunkData;
import net.minecraft.server.management.PlayerChunkMapEntry;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import ricky.ceu.gtvoidtech.common.VTConfigHolder;

public class EntityCollapsarBlast extends Entity {

    // Радиус читается из конфига при спавне и фиксируется в NBT:
    // смена конфига не меняет уже летящий взрыв
    private int maxChunkRadius;
    private double maxBlockRadius;
    private double maxBlockRadiusSq;
    private int maxChunkRadiusSq;

    // Возобновляемый обход кольцами квадрата (чебышевский радиус + курсор на периметре)
    private int ringRadius = 0;
    private int ringCursor = 0;

    private int lastDx;
    private int lastDz;
    private boolean blastLoadedChunk = false;

    public EntityCollapsarBlast(World worldIn) {
        super(worldIn);
        this.noClip = true;
        this.isImmuneToFire = true;
        applyRadius(VTConfigHolder.collapsar.blastChunkRadius);
    }

    public EntityCollapsarBlast(World worldIn, double x, double y, double z) {
        this(worldIn);
        this.setPosition(x, y, z);
    }

    private void applyRadius(int chunks) {
        this.maxChunkRadius = Math.max(1, chunks);
        this.maxBlockRadius = maxChunkRadius * 16.0;
        this.maxBlockRadiusSq = maxBlockRadius * maxBlockRadius;
        this.maxChunkRadiusSq = maxChunkRadius * maxChunkRadius;
    }

    private long budgetNanos() {
        return (long) (VTConfigHolder.collapsar.blastBudgetMsPerTick * 1_000_000L);
    }

    @Override
    protected void entityInit() {}

    @SideOnly(Side.CLIENT)
    private boolean isClientPaused() {
        return Minecraft.getMinecraft().isGamePaused();
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (world.isRemote) return;
        if (FMLCommonHandler.instance().getSide().isClient() && isClientPaused()) return;

        int centerChunkX = (int) Math.floor(posX) >> 4;
        int centerChunkZ = (int) Math.floor(posZ) >> 4;

        long deadline = System.nanoTime() + budgetNanos();
        boolean finished = false;

        while (System.nanoTime() < deadline) {
            if (!nextRingChunk()) {
                finished = true;
                break;
            }
            processChunk(centerChunkX + lastDx, centerChunkZ + lastDz);
        }

        // Волна мгновенной смерти по текущему радиусу обхода
        double blockRadius = ringRadius * 16.0;
        if (blockRadius > 0) {
            AxisAlignedBB box = new AxisAlignedBB(
                    posX - blockRadius, 0, posZ - blockRadius,
                    posX + blockRadius, 256, posZ + blockRadius);
            for (EntityLivingBase entity : world.getEntitiesWithinAABB(EntityLivingBase.class, box)) {
                if (entity instanceof EntityPlayer && ((EntityPlayer) entity).isCreative()) continue;
                if (blockRadius >= Math.hypot(entity.posX - posX, entity.posZ - posZ)) {
                    entity.setHealth(0.0F);
                    entity.attackEntityFrom(DamageSource.OUT_OF_WORLD, Float.MAX_VALUE);
                    entity.setDead();
                }
            }
        }

        if (finished) {
            setDead();
        }
    }

    /** Следующий чанк обхода; координаты в lastDx/lastDz. false — обход завершён. */
    private boolean nextRingChunk() {
        while (ringRadius <= maxChunkRadius) {
            int r = ringRadius;
            int perimeter = (r == 0) ? 1 : 8 * r;
            if (ringCursor >= perimeter) {
                ringRadius++;
                ringCursor = 0;
                continue;
            }
            int i = ringCursor++;
            if (r == 0) {
                lastDx = 0;
                lastDz = 0;
            } else {
                int side = 2 * r;
                if (i < side) {
                    lastDx = -r + i;
                    lastDz = -r;
                } else if (i < 2 * side) {
                    lastDx = r;
                    lastDz = -r + (i - side);
                } else if (i < 3 * side) {
                    lastDx = r - (i - 2 * side);
                    lastDz = r;
                } else {
                    lastDx = -r;
                    lastDz = r - (i - 3 * side);
                }
            }
            // Углы квадратных колец вне круга — пропускаем без затрат
            if (lastDx * lastDx + lastDz * lastDz > maxChunkRadiusSq) continue;
            return true;
        }
        return false;
    }

    private void processChunk(int chunkX, int chunkZ) {
        Chunk chunk = obtainChunk(chunkX, chunkZ);
        if (chunk == null) return;

        if (annihilateChunkSphere(chunk, chunkX, chunkZ)) {
            chunk.generateSkylightMap();
            chunk.markDirty();
            if (world instanceof WorldServer) {
                PlayerChunkMapEntry entry = ((WorldServer) world).getPlayerChunkMap().getEntry(chunkX, chunkZ);
                if (entry != null) {
                    entry.sendPacket(new SPacketChunkData(chunk, 65535));
                }
            }
        }

        // Специально подгруженный взрывом чанк возвращаем в очередь выгрузки
        if (blastLoadedChunk && world instanceof WorldServer) {
            ((WorldServer) world).getChunkProvider().queueUnload(chunk);
        }
    }

    /**
     * Загруженные чанки берём как есть; сгенерированные, но выгруженные — дочитываем с диска.
     * Никогда не сгенерированные не трогаем: взрыв не создаёт terrain, чтобы тут же стереть.
     */
    private Chunk obtainChunk(int chunkX, int chunkZ) {
        blastLoadedChunk = false;
        if (world.isBlockLoaded(new BlockPos(chunkX << 4, 64, chunkZ << 4))) {
            return world.getChunk(chunkX, chunkZ);
        }
        if (!(world instanceof WorldServer)) return null;
        ChunkProviderServer provider = ((WorldServer) world).getChunkProvider();
        if (!provider.chunkExists(chunkX, chunkZ)) return null;
        Chunk chunk = provider.loadChunk(chunkX, chunkZ);
        if (chunk != null) blastLoadedChunk = true;
        return chunk;
    }

    /** Сферическая зачистка: окно по Y ограничено h = sqrt(R^2 - d^2). Бедрок и воздух не трогаем. */
    private boolean annihilateChunkSphere(Chunk chunk, int chunkX, int chunkZ) {
        ExtendedBlockStorage[] storageArray = chunk.getBlockStorageArray();
        IBlockState air = Blocks.AIR.getDefaultState();
        BlockPos.MutableBlockPos mutPos = new BlockPos.MutableBlockPos();
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;
        boolean modified = false;

        for (int x = 0; x < 16; x++) {
            double dx = baseX + x + 0.5 - posX;
            double dxSq = dx * dx;
            for (int z = 0; z < 16; z++) {
                double dz = baseZ + z + 0.5 - posZ;
                double dHorizSq = dxSq + dz * dz;
                if (dHorizSq > maxBlockRadiusSq) continue;

                double h = Math.sqrt(maxBlockRadiusSq - dHorizSq);
                int yMin = Math.max(0, (int) Math.floor(posY - h));
                int yMax = Math.min(255, (int) Math.ceil(posY + h));
                if (yMin > yMax) continue;

                int secMin = yMin >> 4;
                int secMax = yMax >> 4;
                for (int s = secMin; s <= secMax; s++) {
                    ExtendedBlockStorage storage = storageArray[s];
                    if (storage == Chunk.NULL_BLOCK_STORAGE || storage.isEmpty()) continue;
                    int yLo = Math.max(yMin, s << 4);
                    int yHi = Math.min(yMax, (s << 4) + 15);
                    for (int y = yLo; y <= yHi; y++) {
                        int ly = y & 15;
                        IBlockState state = storage.get(x, ly, z);
                        if (state.getBlock() != Blocks.AIR && state.getBlock() != Blocks.BEDROCK) {
                            mutPos.setPos(baseX + x, y, baseZ + z);
                            if (state.getBlock().hasTileEntity(state)) {
                                world.removeTileEntity(mutPos);
                            }
                            storage.set(x, ly, z, air);
                            modified = true;
                        }
                    }
                }
            }
        }
        return modified;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound compound) {
        applyRadius(compound.hasKey("MaxChunkRadius") ? compound.getInteger("MaxChunkRadius") :
                VTConfigHolder.collapsar.blastChunkRadius);
        this.ringRadius = compound.getInteger("RingRadius");
        this.ringCursor = compound.getInteger("RingCursor");
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound compound) {
        compound.setInteger("MaxChunkRadius", maxChunkRadius);
        compound.setInteger("RingRadius", ringRadius);
        compound.setInteger("RingCursor", ringCursor);
    }
}
