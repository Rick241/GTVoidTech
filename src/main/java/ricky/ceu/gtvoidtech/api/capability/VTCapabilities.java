package ricky.ceu.gtvoidtech.api.capability;

import net.minecraft.nbt.NBTBase;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.CapabilityManager;

import org.jetbrains.annotations.Nullable;

public class VTCapabilities {

    @CapabilityInject(IQubitContainer.class)
    public static Capability<IQubitContainer> CAPABILITY_QUBIT = null;

    public static void init() {
        CapabilityManager.INSTANCE.register(IQubitContainer.class, new Capability.IStorage<IQubitContainer>() {

            @Override
            public @Nullable NBTBase writeNBT(Capability<IQubitContainer> capability, IQubitContainer instance,
                                              EnumFacing side) {
                return null;
            }

            @Override
            public void readNBT(Capability<IQubitContainer> capability, IQubitContainer instance, EnumFacing side,
                                NBTBase nbt) {}
        }, () -> null);
    }
}
