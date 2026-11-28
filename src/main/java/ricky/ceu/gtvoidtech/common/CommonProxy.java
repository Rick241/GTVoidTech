package ricky.ceu.gtvoidtech.common;

import java.util.Objects;
import java.util.function.Function;

import appeng.api.AEApi;
import appeng.api.parts.IPart;
import appeng.api.util.AEPartLocation;
import appeng.tile.networking.TileCableBus;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.IGuiHandler;
import net.minecraftforge.registries.IForgeRegistry;

import gregtech.api.GregTechAPI;
import gregtech.api.block.VariantItemBlock;
import gregtech.api.unification.material.event.MaterialEvent;
import gregtech.api.unification.material.event.MaterialRegistryEvent;
import gregtech.api.unification.material.event.PostMaterialEvent;

import ricky.ceu.gtvoidtech.GTVoidTech;
import ricky.ceu.gtvoidtech.api.GTApi;
import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.api.recipes.multiblock.VTAirCollectorRecipes;
import ricky.ceu.gtvoidtech.api.recipes.multiblock.VTBedrockCrusherRecipes;
import ricky.ceu.gtvoidtech.api.unification.materials.VTMaterials;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockCoil;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockComponentCasing;
import ricky.ceu.gtvoidtech.common.container.ContainerPatternTerminal;
import ricky.ceu.gtvoidtech.common.item.VTMetaItems;
import ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities;
import ricky.ceu.gtvoidtech.recipes.VTComponentCasingRecipes;
import ricky.ceu.gtvoidtech.recipes.VTRecipes;
import ricky.ceu.gtvoidtech.common.parts.PartPatternTerminal;

@Mod.EventBusSubscriber(modid = GTVoidTech.MODID)
public abstract class CommonProxy implements IGuiHandler {

    public void preInit() {
        VTRecipeMaps.init();
        VTMetaBlocks.init();
        VTMetaItems.init();
        VTMetaTileEntities.init();
    }


    public void init() {
        VTBedrockCrusherRecipes.init();
        VTAirCollectorRecipes.init();
        VTComponentCasingRecipes.init();

        // Получаем состояние блока (неактивное)
        IBlockState coilState = VTMetaBlocks.COIL_BLOCKS.getState(VTBlockCoil.CoilType.GRAPHITE_COIL);

        // Регистрируем катушку: ключ — состояние блока, значение — объект с характеристиками (enum)
        GregTechAPI.HEATING_COILS.put(coilState, VTBlockCoil.CoilType.GRAPHITE_COIL);
    }

    public void postInit() {}

    @SubscribeEvent()
    public static void registerRecipes(RegistryEvent.Register<IRecipe> event) {
        VTRecipes.init();
    }

    // ==================Регистрация Обшивок=================//
    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        IForgeRegistry<Block> registry = event.getRegistry();
        registry.register(VTMetaBlocks.LARGE_MULTIBLOCK_CASING);
        registry.register(VTMetaBlocks.UNIQUE_CASINGS);
        registry.register(VTMetaBlocks.COIL_BLOCKS);
        registry.register(VTMetaBlocks.MOTOR_CASING);
        registry.register(VTMetaBlocks.PISTON_CASING);
        registry.register(VTMetaBlocks.PUMP_CASING);
        registry.register(VTMetaBlocks.CONVEYOR_CASING);
        registry.register(VTMetaBlocks.ROBOT_ARM_CASING);
        registry.register(VTMetaBlocks.EMITTER_CASING);
        registry.register(VTMetaBlocks.SENSOR_CASING);
        registry.register(VTMetaBlocks.FIELD_GEN_CASING);
    }

    // ==================Регистрация блоков типа ItemBlock===//
    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        IForgeRegistry<Item> registry = event.getRegistry();
        registry.register(createItemBlock(VTMetaBlocks.LARGE_MULTIBLOCK_CASING, VariantItemBlock::new));
        registry.register(createItemBlock(VTMetaBlocks.UNIQUE_CASINGS, VariantItemBlock::new));
        registry.register(createItemBlock(VTMetaBlocks.COIL_BLOCKS, VariantItemBlock::new));
        registry.register(createItemBlock(VTMetaBlocks.MOTOR_CASING, VariantItemBlock::new));
        registry.register(createItemBlock(VTMetaBlocks.PISTON_CASING, VariantItemBlock::new));
        registry.register(createItemBlock(VTMetaBlocks.PUMP_CASING, VariantItemBlock::new));
        registry.register(createItemBlock(VTMetaBlocks.CONVEYOR_CASING, VariantItemBlock::new));
        registry.register(createItemBlock(VTMetaBlocks.ROBOT_ARM_CASING, VariantItemBlock::new));
        registry.register(createItemBlock(VTMetaBlocks.EMITTER_CASING, VariantItemBlock::new));
        registry.register(createItemBlock(VTMetaBlocks.SENSOR_CASING, VariantItemBlock::new));
        registry.register(createItemBlock(VTMetaBlocks.FIELD_GEN_CASING, VariantItemBlock::new));
    }

    @SubscribeEvent
    public static void registerMaterials(MaterialEvent event) {
        VTMaterials.init();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void lateMaterialChanges(PostMaterialEvent event) {
        VTMaterials.initChanges();
    }

    @SubscribeEvent
    public static void createMaterialRegistry(MaterialRegistryEvent event) {
        GregTechAPI.materialManager.createRegistry(GTVoidTech.MODID);
    }

    private static <T extends Block> ItemBlock createItemBlock(T block, Function<T, ItemBlock> producer) {
        ItemBlock itemBlock = producer.apply(block);
        itemBlock.setRegistryName(Objects.requireNonNull(block.getRegistryName()));
        return itemBlock;
    }

    @SubscribeEvent
    public static void syncConfigValues(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (event.getModID().equals(GTVoidTech.MODID)) {
            ConfigManager.sync(GTVoidTech.MODID, Config.Type.INSTANCE);
        }
    }


    @Override
    public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (ID == 100) {
            TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
            if (te instanceof TileCableBus cable) {
                IPart part = cable.getPart(AEPartLocation.INTERNAL); // или нужная сторона
                if (part instanceof PartPatternTerminal terminal) {
                    return new ContainerPatternTerminal(player.inventory, terminal);
                }
            }
        }
        return null;
    }
}
