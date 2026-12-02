package ricky.ceu.gtvoidtech.common.item.armor;

import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

@Mod.EventBusSubscriber(modid = "gtvoidtech")
public class VTArmor {

    public static final Item HAZMAT_HELMET = new ItemHazmatArmor("hazmat_helmet", EntityEquipmentSlot.HEAD);
    public static final Item HAZMAT_CHESTPLATE = new ItemHazmatArmor("hazmat_chestplate", EntityEquipmentSlot.CHEST);
    public static final Item HAZMAT_LEGGINGS = new ItemHazmatArmor("hazmat_leggings", EntityEquipmentSlot.LEGS);
    public static final Item HAZMAT_BOOTS = new ItemHazmatArmor("hazmat_boots", EntityEquipmentSlot.FEET);

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(
                HAZMAT_HELMET,
                HAZMAT_CHESTPLATE,
                HAZMAT_LEGGINGS,
                HAZMAT_BOOTS
        );
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        registerItemModel(HAZMAT_HELMET);
        registerItemModel(HAZMAT_CHESTPLATE);
        registerItemModel(HAZMAT_LEGGINGS);
        registerItemModel(HAZMAT_BOOTS);
    }

    @SideOnly(Side.CLIENT)
    private static void registerItemModel(Item item) {
        ModelLoader.setCustomModelResourceLocation(
                item, 0,
                new ModelResourceLocation(Objects.requireNonNull(item.getRegistryName()), "inventory")
        );
    }
}
