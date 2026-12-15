package ricky.ceu.gtvoidtech.common.pipelike.qubit;

import net.minecraft.world.World;

import gregtech.api.pipenet.WorldPipeNet;

public class WorldQubitPipeNet extends WorldPipeNet<QubitPipeProperties, QubitPipeNet> {

    private static final String DATA_ID = "gtvoidtech_qubit_cable_net";

    public WorldQubitPipeNet(String name) {
        super(name);
    }

    public static WorldQubitPipeNet getWorldPipeNet(World world) {
        WorldQubitPipeNet netWorldData = (WorldQubitPipeNet) world.loadData(WorldQubitPipeNet.class, DATA_ID);
        if (netWorldData == null) {
            netWorldData = new WorldQubitPipeNet(DATA_ID);
            world.setData(DATA_ID, netWorldData);
        }
        netWorldData.setWorldAndInit(world);
        return netWorldData;
    }

    @Override
    protected QubitPipeNet createNetInstance() {
        return new QubitPipeNet(this);
    }
}
