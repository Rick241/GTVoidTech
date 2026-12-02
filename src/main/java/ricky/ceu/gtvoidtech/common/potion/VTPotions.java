package ricky.ceu.gtvoidtech.common.potion;

import net.minecraft.potion.Potion;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = "gtvoidtech") // убедитесь, что modid совпадает с вашим
public class VTPotions {

    public static final Potion ABRAZIVE_CLOUD_BLOCK = new PotionAbrasiveCloud();

    @SubscribeEvent
    public static void registerPotions(RegistryEvent.Register<Potion> event) {
        event.getRegistry().register(ABRAZIVE_CLOUD_BLOCK);
    }
}
