package ricky.ceu.gtvoidtech.common.entity;

import java.util.List;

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
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class EntityCollapsarBlast extends Entity {

    public static final int MAX_CHUNK_RADIUS = 64; // 64 чанка = 1024 блока
    private static final double MAX_BLOCK_RADIUS = MAX_CHUNK_RADIUS * 16.0;
    private static final double MAX_BLOCK_RADIUS_SQ = MAX_BLOCK_RADIUS * MAX_BLOCK_RADIUS;

    private int currentChunkRadius = 0;

    public EntityCollapsarBlast(World worldIn) {
        super(worldIn);
        this.noClip = true;
        this.isImmuneToFire = true;
    }

    public EntityCollapsarBlast(World worldIn, double x, double y, double z) {
        this(worldIn);
        this.setPosition(x, y, z);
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
        if (FMLCommonHandler.instance().getSide().isClient() && isClientPaused()) {
            return;
        }

        int centerBlockX = (int) Math.floor(posX);
        int centerBlockZ = (int) Math.floor(posZ);
        int centerChunkX = centerBlockX >> 4;
        int centerChunkZ = centerBlockZ >> 4;

        // 4 чанка за тик -> весь круг радиусом 64 чанка сотрётся за 0.8 секунды (16 тиков)
        int step = 4;
        int nextRadius = Math.min(MAX_CHUNK_RADIUS, currentChunkRadius + step);

        for (int dx = -nextRadius; nextRadius >= dx; dx++) {
            for (int dz = -nextRadius; nextRadius >= dz; dz++) {
                double distChunks = Math.hypot(dx, dz);
                // Запас +1.5 чанка гарантирует захват пограничных чанков на окружности
                if ((currentChunkRadius == 0 || distChunks > currentChunkRadius - 1.5) &&
                        nextRadius + 1.5 >= distChunks) {
                    annihilateChunkCircleToBedrock(centerChunkX + dx, centerChunkZ + dz, centerBlockX, centerBlockZ);
                }
            }
        }

        // Моментальная аннигиляция всех живых существ в текущем круге
        double blockRadius = nextRadius * 16.0;
        AxisAlignedBB box = new AxisAlignedBB(
                posX - blockRadius, 0, posZ - blockRadius,
                posX + blockRadius, 256, posZ + blockRadius);
        List<EntityLivingBase> entities = world.getEntitiesWithinAABB(EntityLivingBase.class, box);
        for (EntityLivingBase entity : entities) {
            if (entity instanceof EntityPlayer && ((EntityPlayer) entity).isCreative()) {
                continue;
            }
            if (blockRadius >= Math.hypot(entity.posX - posX, entity.posZ - posZ)) {
                entity.setHealth(0.0F);
                entity.attackEntityFrom(DamageSource.OUT_OF_WORLD, Float.MAX_VALUE);
                entity.setDead();
            }
        }

        this.currentChunkRadius = nextRadius;
        if (this.currentChunkRadius >= MAX_CHUNK_RADIUS) {
            setDead();
        }
    }

    private void annihilateChunkCircleToBedrock(int chunkX, int chunkZ, int centerBlockX, int centerBlockZ) {
        if (!world.isBlockLoaded(new BlockPos(chunkX << 4, 64, chunkZ << 4))) {
            return;
        }
        Chunk chunk = world.getChunk(chunkX, chunkZ);
        ExtendedBlockStorage[] storageArray = chunk.getBlockStorageArray();
        IBlockState air = Blocks.AIR.getDefaultState();
        BlockPos.MutableBlockPos mutPos = new BlockPos.MutableBlockPos();

        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;
        boolean modified = false;

        for (int x = 0; 16 > x; x++) {
            int worldX = baseX + x;
            double dx = worldX - centerBlockX;
            double dxSq = dx * dx;

            for (int z = 0; 16 > z; z++) {
                int worldZ = baseZ + z;
                double dz = worldZ - centerBlockZ;

                // По-блочная проверка попадания в круг радиусом 1024 блока (64 чанка)
                if (dxSq + dz * dz > MAX_BLOCK_RADIUS_SQ) {
                    continue;
                }

                for (int storageY = storageArray.length - 1; storageY >= 0; storageY--) {
                    ExtendedBlockStorage storage = storageArray[storageY];
                    if (storage == Chunk.NULL_BLOCK_STORAGE || storage.isEmpty()) {
                        continue;
                    }

                    int minY = storageY << 4;
                    for (int y = 0; 16 > y; y++) {
                        IBlockState state = storage.get(x, y, z);
                        if (state.getBlock() != Blocks.AIR && state.getBlock() != Blocks.BEDROCK) {
                            mutPos.setPos(worldX, minY + y, worldZ);
                            if (state.getBlock().hasTileEntity(state)) {
                                world.removeTileEntity(mutPos);
                            }
                            storage.set(x, y, z, air);
                            modified = true;
                        }
                    }
                }
            }
        }

        if (modified) {
            chunk.generateSkylightMap();
            chunk.markDirty();

            if (world instanceof WorldServer) {
                WorldServer ws = (WorldServer) world;
                PlayerChunkMapEntry entry = ws.getPlayerChunkMap().getEntry(chunkX, chunkZ);
                if (entry != null) {
                    entry.sendPacket(new SPacketChunkData(chunk, 65535));
                }
            }
        }
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound compound) {
        this.currentChunkRadius = compound.getInteger("Radius");
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound compound) {
        compound.setInteger("Radius", this.currentChunkRadius);
    }
}
