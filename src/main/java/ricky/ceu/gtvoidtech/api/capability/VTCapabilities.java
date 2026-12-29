package ricky.ceu.gtvoidtech.api.capability;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.CapabilityManager;

import org.jetbrains.annotations.Nullable;

public class VTCapabilities {

    @CapabilityInject(IQubitContainer.class)
    public static Capability<IQubitContainer> CAPABILITY_QUBIT = null;

    public static void init() {
        CapabilityManager.INSTANCE.register(IQubitContainer.class,
                new Capability.IStorage<IQubitContainer>() {

                    @Override
                    @Nullable
                    public NBTBase writeNBT(Capability<IQubitContainer> capability,
                                            IQubitContainer instance, EnumFacing side) {
                        return instance.serializeNBT();
                    }

                    @Override
                    public void readNBT(Capability<IQubitContainer> capability,
                                        IQubitContainer instance, EnumFacing side, NBTBase nbt) {
                        if (nbt instanceof NBTTagCompound) {
                            instance.deserializeNBT((NBTTagCompound) nbt);
                        }
                    }
                },
                // Default implementation: пустой контейнер с нулевой ёмкостью
                // вместо null, чтобы избежать NPE при запросе capability у блока без реализации
                () -> new IQubitContainer() {

                    @Override
                    public long getQubitStored() {
                        return 0;
                    }

                    @Override
                    public long getQubitCapacity() {
                        return 0;
                    }

                    @Override
                    public long getQubitPerTick() {
                        return 0;
                    }

                    @Override
                    public long addQubit(long amount) {
                        return 0;
                    }

                    @Override
                    public long removeQubit(long amount) {
                        return 0;
                    }

                    @Override
                    public boolean isOutput() {
                        return false;
                    }

                    @Override
                    public net.minecraft.nbt.NBTTagCompound serializeNBT() {
                        return new NBTTagCompound();
                    }

                    @Override
                    public void deserializeNBT(net.minecraft.nbt.NBTTagCompound compound) {}
                });
    }
}
