package ricky.ceu.gtvoidtech.client;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import appeng.api.parts.IPart;
import appeng.api.util.AEPartLocation;
import appeng.tile.networking.TileCableBus;
import ricky.ceu.gtvoidtech.api.render.VTTextures;
import ricky.ceu.gtvoidtech.client.gui.GuiPatternTerminal;
import ricky.ceu.gtvoidtech.client.renderer.TESRBlackHole;
import ricky.ceu.gtvoidtech.common.CommonProxy;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.tileentity.TileEntityBlackHole;

@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(Side.CLIENT)
public class ClientProxy extends CommonProxy {

    @Override
    public void preInit() {
        super.preInit();
        VTTextures.preInit();
        VTMetaBlocks.registerItemModels();
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBlackHole.class, new TESRBlackHole());
    }

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        VTMetaBlocks.registerItemModels();
    }

    @Override
    public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (ID == 100) {
            TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
            if (te instanceof TileCableBus cable) {
                for (AEPartLocation side : AEPartLocation.SIDE_LOCATIONS) {
                    IPart part = cable.getPart(side);
                    if (part instanceof ricky.ceu.gtvoidtech.common.parts.PartPatternTerminal terminal) {
                        return new GuiPatternTerminal(player.inventory, terminal);
                    }
                }
            }
        }
        return null;
    }
}
