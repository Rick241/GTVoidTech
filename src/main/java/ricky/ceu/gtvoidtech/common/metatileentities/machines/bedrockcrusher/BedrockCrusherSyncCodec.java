package ricky.ceu.gtvoidtech.common.metatileentities.machines.bedrockcrusher;

import net.minecraft.network.PacketBuffer;

public final class BedrockCrusherSyncCodec {

    public static final int DATA_ID = 101;

    private BedrockCrusherSyncCodec() {}

    public static void write(BedrockCrusherState state, PacketBuffer buf) {
        state.writeToBuffer(buf);
    }

    public static void read(BedrockCrusherState state, PacketBuffer buf) {
        state.readFromBuffer(buf);
    }
}
