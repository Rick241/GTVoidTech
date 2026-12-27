package ricky.ceu.gtvoidtech.common.metatileentities.machines.bedrockcrusher;

import java.util.Objects;

import javax.annotation.Nullable;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;

public final class BedrockCrusherState {

    private int destroyedCount;
    private int bedrockLayers;
    private boolean voidBreachOpen;
    @Nullable
    private BlockPos nextBlockPos;
    @Nullable
    private BlockPos scannerPos;

    public int getDestroyedCount() {
        return destroyedCount;
    }

    public void setDestroyedCount(int v) {
        this.destroyedCount = v;
    }

    public int getBedrockLayers() {
        return bedrockLayers;
    }

    public void setBedrockLayers(int v) {
        this.bedrockLayers = v;
    }

    public boolean isVoidBreachOpen() {
        return voidBreachOpen;
    }

    public void setVoidBreachOpen(boolean v) {
        this.voidBreachOpen = v;
    }

    @Nullable
    public BlockPos getNextBlockPos() {
        return nextBlockPos;
    }

    public void setNextBlockPos(@Nullable BlockPos pos) {
        this.nextBlockPos = pos;
    }

    @Nullable
    public BlockPos getScannerPos() {
        return scannerPos;
    }

    public void setScannerPos(@Nullable BlockPos pos) {
        this.scannerPos = pos;
    }

    public boolean canMine() {
        return nextBlockPos != null && !voidBreachOpen && bedrockLayers > 0;
    }

    public void writeToNBT(NBTTagCompound tag) {
        tag.setInteger("DestroyedCount", destroyedCount);
        tag.setInteger("BedrockLayers", bedrockLayers);
        tag.setBoolean("VoidBreachOpen", voidBreachOpen);
        tag.setBoolean("HasNextBlock", nextBlockPos != null);
        if (nextBlockPos != null) tag.setLong("NextBlockPos", nextBlockPos.toLong());
        tag.setBoolean("HasScannerPos", scannerPos != null);
        if (scannerPos != null) tag.setLong("ScannerPos", scannerPos.toLong());
    }

    public void readFromNBT(NBTTagCompound tag) {
        destroyedCount = tag.getInteger("DestroyedCount");
        bedrockLayers = tag.getInteger("BedrockLayers");
        voidBreachOpen = tag.getBoolean("VoidBreachOpen");
        nextBlockPos = tag.getBoolean("HasNextBlock") ? BlockPos.fromLong(tag.getLong("NextBlockPos")) : null;
        scannerPos = tag.getBoolean("HasScannerPos") ? BlockPos.fromLong(tag.getLong("ScannerPos")) : null;
    }

    public void writeToBuffer(PacketBuffer buf) {
        buf.writeVarInt(destroyedCount);
        buf.writeVarInt(bedrockLayers);
        buf.writeBoolean(voidBreachOpen);
        buf.writeBoolean(nextBlockPos != null);
        if (nextBlockPos != null) buf.writeBlockPos(nextBlockPos);
        buf.writeBoolean(scannerPos != null);
        if (scannerPos != null) buf.writeBlockPos(scannerPos);
    }

    public void readFromBuffer(PacketBuffer buf) {
        destroyedCount = buf.readVarInt();
        bedrockLayers = buf.readVarInt();
        voidBreachOpen = buf.readBoolean();
        nextBlockPos = buf.readBoolean() ? buf.readBlockPos() : null;
        scannerPos = buf.readBoolean() ? buf.readBlockPos() : null;
    }

    public boolean contentEquals(@Nullable BedrockCrusherState other) {
        if (other == null) return false;
        return destroyedCount == other.destroyedCount && bedrockLayers == other.bedrockLayers &&
                voidBreachOpen == other.voidBreachOpen && Objects.equals(nextBlockPos, other.nextBlockPos) &&
                Objects.equals(scannerPos, other.scannerPos);
    }

    @Override
    public BedrockCrusherState clone() {
        BedrockCrusherState s = new BedrockCrusherState();
        s.destroyedCount = destroyedCount;
        s.bedrockLayers = bedrockLayers;
        s.voidBreachOpen = voidBreachOpen;
        s.nextBlockPos = nextBlockPos;
        s.scannerPos = scannerPos;
        return s;
    }
}
