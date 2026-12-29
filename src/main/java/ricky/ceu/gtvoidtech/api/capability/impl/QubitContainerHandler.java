package ricky.ceu.gtvoidtech.api.capability.impl;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.capabilities.Capability;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.metatileentity.MTETrait;
import gregtech.api.metatileentity.MetaTileEntity;

import ricky.ceu.gtvoidtech.api.capability.IQubitContainer;
import ricky.ceu.gtvoidtech.api.capability.VTCapabilities;

public class QubitContainerHandler extends MTETrait implements IQubitContainer {

    private final long capacity;
    private final long maxPerTick;
    private final boolean isOutput;
    private long stored;

    public QubitContainerHandler(@NotNull MetaTileEntity metaTileEntity, long capacity, long maxPerTick,
                                 boolean isOutput) {
        super(metaTileEntity);
        this.capacity = capacity;
        this.maxPerTick = maxPerTick;
        this.isOutput = isOutput;
    }

    @Override
    @NotNull
    public String getName() {
        return "QubitContainer";
    }

    @Override
    public <T> @Nullable T getCapability(Capability<T> capability) {
        if (capability == VTCapabilities.CAPABILITY_QUBIT) {
            return VTCapabilities.CAPABILITY_QUBIT.cast(this);
        }
        return null;
    }

    @Override
    public long getQubitStored() {
        return stored;
    }

    @Override
    public long getQubitCapacity() {
        return capacity;
    }

    @Override
    public long getQubitPerTick() {
        return maxPerTick;
    }

    @Override
    public long addQubit(long amount) {
        if (amount <= 0) return 0;
        long toAdd = Math.min(amount, capacity - stored);
        if (toAdd > 0) {
            stored += toAdd;
            metaTileEntity.markDirty();
        }
        return toAdd;
    }

    @Override
    public long removeQubit(long amount) {
        if (amount <= 0) return 0;
        long toRemove = Math.min(amount, stored);
        if (toRemove > 0) {
            stored -= toRemove;
            metaTileEntity.markDirty();
        }
        return toRemove;
    }

    @Override
    public boolean isOutput() {
        return isOutput;
    }

    @Override
    @NotNull
    public NBTTagCompound serializeNBT() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setLong("QubitStored", stored);
        return tag;
    }

    @Override
    public void deserializeNBT(@NotNull NBTTagCompound compound) {
        this.stored = compound.getLong("QubitStored");
    }
}
