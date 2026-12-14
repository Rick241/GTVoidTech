package ricky.ceu.gtvoidtech.common;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = "gtvoidtech")
public class VTSounds {

    public static final SoundEvent BLACK_HOLE_HUM = new SoundEvent(new ResourceLocation("gtvoidtech", "black_hole_hum"))
            .setRegistryName("black_hole_hum");

    @SubscribeEvent
    public static void registerSounds(RegistryEvent.Register<SoundEvent> event) {
        event.getRegistry().register(BLACK_HOLE_HUM);
    }
}
