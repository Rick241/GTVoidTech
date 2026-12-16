package ricky.ceu.gtvoidtech.common.pipelike.qubit;

import java.util.List;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.items.toolitem.ToolClasses;
import gregtech.api.items.toolitem.ToolHelper;
import gregtech.api.pipenet.block.BlockPipe;
import gregtech.api.pipenet.tile.IPipeTile;
import gregtech.api.pipenet.tile.TileEntityPipeBase;

import ricky.ceu.gtvoidtech.api.GTApi;
import ricky.ceu.gtvoidtech.api.capability.VTCapabilities;
import ricky.ceu.gtvoidtech.api.render.QubitPipeRenderer;

public class BlockQubitPipe extends BlockPipe<QubitPipeType, QubitPipeProperties, WorldQubitPipeNet> {

    private final QubitPipeType pipeType;

    public BlockQubitPipe(QubitPipeType pipeType) {
        this.pipeType = pipeType;
        setCreativeTab(GTApi.TAB_VT);
        setHarvestLevel(ToolClasses.WIRE_CUTTER, 1);
    }

    @Override
    public Class<QubitPipeType> getPipeTypeClass() {
        return QubitPipeType.class;
    }

    @Override
    public WorldQubitPipeNet getWorldPipeNet(World world) {
        return WorldQubitPipeNet.getWorldPipeNet(world);
    }

    @Override
    public TileEntityPipeBase<QubitPipeType, QubitPipeProperties> createNewTileEntity(boolean supportsTicking) {
        return new TileEntityQubitPipe();
    }

    @Override
    public QubitPipeProperties createProperties(IPipeTile<QubitPipeType, QubitPipeProperties> pipeTile) {
        QubitPipeType type = pipeTile.getPipeType();
        if (type == null) type = this.pipeType;
        return type.getProperties();
    }

    @Override
    public QubitPipeProperties createItemProperties(ItemStack itemStack) {
        return this.pipeType.getProperties();
    }

    @Override
    public ItemStack getDropItem(IPipeTile<QubitPipeType, QubitPipeProperties> pipeTile) {
        return new ItemStack(this, 1, 0);
    }

    @Override
    public QubitPipeProperties getFallbackType() {
        return this.pipeType.getProperties();
    }

    @Override
    public QubitPipeType getItemPipeType(ItemStack itemStack) {
        return this.pipeType;
    }

    @Override
    protected boolean isPipeTool(@NotNull ItemStack stack) {
        return ToolHelper.isTool(stack, ToolClasses.WIRE_CUTTER);
    }

    @Override
    public void setTileEntityData(TileEntityPipeBase<QubitPipeType, QubitPipeProperties> tileEntity,
                                  ItemStack itemStack) {
        tileEntity.setPipeData(this, this.pipeType);
    }

    @Override
    public void getSubBlocks(@NotNull CreativeTabs itemIn, @NotNull NonNullList<ItemStack> items) {
        items.add(new ItemStack(this, 1, 0));
    }

    @Override
    public boolean canPipesConnect(IPipeTile<QubitPipeType, QubitPipeProperties> selfTile, EnumFacing side,
                                   IPipeTile<QubitPipeType, QubitPipeProperties> targetTile) {
        return targetTile instanceof TileEntityQubitPipe;
    }

    @Override
    public boolean canPipeConnectToBlock(IPipeTile<QubitPipeType, QubitPipeProperties> selfTile, EnumFacing side,
                                         @Nullable TileEntity tile) {
        return tile != null && tile.hasCapability(VTCapabilities.CAPABILITY_QUBIT, side.getOpposite());
    }

    @Override
    public boolean isHoldingPipe(EntityPlayer player) {
        if (player == null) return false;
        ItemStack main = player.getHeldItemMainhand();
        ItemStack off = player.getHeldItemOffhand();
        return isPipeOrWireCutter(main) || isPipeOrWireCutter(off);
    }

    private boolean isPipeOrWireCutter(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.getItem() instanceof ItemBlock &&
                ((ItemBlock) stack.getItem()).getBlock() instanceof BlockQubitPipe) {
            return true;
        }
        return stack.getItem().getToolClasses(stack).contains(ToolClasses.WIRE_CUTTER);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public @NotNull EnumBlockRenderType getRenderType(@NotNull IBlockState state) {
        return QubitPipeRenderer.INSTANCE.getBlockRenderType();
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected Pair<TextureAtlasSprite, Integer> getParticleTexture(World world, BlockPos blockPos) {
        return Pair.of(QubitPipeRenderer.INSTANCE.getParticleTexture(this.pipeType, null), 0xFFFFFF);
    }

    @Override
    public void addInformation(@NotNull ItemStack stack, @Nullable World player, @NotNull List<String> tooltip,
                               @NotNull ITooltipFlag advanced) {
        tooltip.add(I18n.format("gtvoidtech.pipe.qubit.tooltip.1"));
        tooltip.add(
                I18n.format("gtvoidtech.pipe.qubit.throughput", this.pipeType.getProperties().getMaxQubitPerTick()));
    }
}
