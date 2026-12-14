package ricky.ceu.gtvoidtech.common.network;

import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class VTNetworkHandler {

    public static final SimpleNetworkWrapper NETWORK = NetworkRegistry.INSTANCE.newSimpleChannel("gtvoidtech");
    private static int packetId = 0;

    public static void init() {
        NETWORK.registerMessage(
                PacketCollapsarFlash.Handler.class,
                PacketCollapsarFlash.class,
                packetId++,
                Side.CLIENT);
    }
}
