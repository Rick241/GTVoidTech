package ricky.ceu.gtvoidtech.common;

import static ricky.ceu.gtvoidtech.common.block.VTMetaBlocks.*;

import java.util.Objects;
import java.util.function.Function;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.IGuiHandler;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.registries.IForgeRegistry;

import gregtech.api.GregTechAPI;
import gregtech.api.block.VariantItemBlock;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.pipenet.block.ItemBlockPipe;
import gregtech.api.unification.material.event.MaterialEvent;
import gregtech.api.unification.material.event.MaterialRegistryEvent;
import gregtech.api.unification.material.event.PostMaterialEvent;
import gregtech.api.util.GTUtility;

import appeng.api.parts.IPart;
import appeng.api.util.AEPartLocation;
import appeng.tile.networking.TileCableBus;
import mcjty.theoneprobe.TheOneProbe;
import mcjty.theoneprobe.api.IProbeHitData;
import mcjty.theoneprobe.api.IProbeInfo;
import mcjty.theoneprobe.api.IProbeInfoProvider;
import mcjty.theoneprobe.api.ProbeMode;
import ricky.ceu.gtvoidtech.GTVoidTech;
import ricky.ceu.gtvoidtech.api.capability.VTCapabilities;
import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.api.recipes.multiblock.VTAirCollectorRecipes;
import ricky.ceu.gtvoidtech.api.recipes.multiblock.VTBedrockCrusherRecipes;
import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.api.unification.modifiedproperties.VTMaterialExtraFlags;
import ricky.ceu.gtvoidtech.api.util.GTVTLog;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockWireCoil;
import ricky.ceu.gtvoidtech.common.container.ContainerPatternTerminal;
import ricky.ceu.gtvoidtech.common.item.VTMetaItems;
import ricky.ceu.gtvoidtech.common.item.behaviors.VoidHazardBehavior;
import ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities;
import ricky.ceu.gtvoidtech.common.network.VTNetworkHandler;
import ricky.ceu.gtvoidtech.common.parts.PartPatternTerminal;
import ricky.ceu.gtvoidtech.common.pipelike.qubit.TileEntityQubitPipe;
import ricky.ceu.gtvoidtech.loaders.recipe.VTDisassemblerRecipes;
import ricky.ceu.gtvoidtech.recipes.VTComponentCasingRecipes;
import ricky.ceu.gtvoidtech.recipes.VTRecipes;

@Mod.EventBusSubscriber(modid = "gtvoidtech")
public abstract class CommonProxy implements IGuiHandler {

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        // Проверяем только в конце серверного тика и раз в секунду (каждые 20 тиков)
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote) {
            return;
        }
        if (event.player.ticksExisted % 20 == 0) {
            VoidHazardBehavior.checkPlayerInventory(event.player);
        }
    }

    public void preInit() {
        VTNetworkHandler.init();
        VTMetaItems.init();
        VTRecipeMaps.init();
        VTMetaBlocks.init();
        VTMetaTileEntities.init();
        VTCapabilities.init();

        for (VTBlockWireCoil.CoilType type : VTBlockWireCoil.CoilType.values()) {
            gregtech.api.GregTechAPI.HEATING_COILS.put(VTMetaBlocks.VT_WIRE_COIL.getState(type), type);
        }
        GameRegistry.registerTileEntity(TileEntityQubitPipe.class, new ResourceLocation("gtvoidtech", "qubit_pipe"));
    }

    public void init() {
        VTBedrockCrusherRecipes.init();
        VTAirCollectorRecipes.init();
        VTComponentCasingRecipes.init();

        if (Loader.isModLoaded("theoneprobe")) {
            TheOneProbe.theOneProbeImp.registerProvider(new IProbeInfoProvider() {

                @Override
                public String getID() {
                    return "gtvoidtech:mte_mod_name";
                }

                @Override
                public void addProbeInfo(ProbeMode mode, IProbeInfo probeInfo, EntityPlayer player,
                                         World world, IBlockState blockState, IProbeHitData data) {
                    MetaTileEntity mte = GTUtility.getMetaTileEntity(world, data.getPos());
                    if (mte != null && "gtvoidtech".equals(mte.metaTileEntityId.getNamespace())) {
                        probeInfo.text(TextFormatting.BLUE + "" + TextFormatting.ITALIC + "GT:Void Tech");
                    }
                }
            });

            TheOneProbe.theOneProbeImp.registerProvider(
                    new ricky.ceu.gtvoidtech.integration.theoneprobe.QubitContainerInfoProvider());
        }
    }

    public void postInit() {
        VTMaterials.initLateChangers();
        VTDisassemblerRecipes.init();
    }

    // ==================Регистрация Обшивок=================//
    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        GTVTLog.info("GTVoidTech debug - Registering Blocks");
        IForgeRegistry<Block> registry = event.getRegistry();
        VTMetaBlocks.processAndRegisterCasings(registry);
        registry.register(VTMetaBlocks.UNIQUE_CASINGS);
        registry.register(VTMetaBlocks.VT_GLASS_CASING);
        registry.register(VTMetaBlocks.ACTIVE_BLOCK_CASING);
        registry.register(VTMetaBlocks.MOTOR_CASING);
        registry.register(VTMetaBlocks.PISTON_CASING);
        registry.register(VTMetaBlocks.PUMP_CASING);
        registry.register(VTMetaBlocks.CONVEYOR_CASING);
        registry.register(VTMetaBlocks.ROBOT_ARM_CASING);
        registry.register(VTMetaBlocks.EMITTER_CASING);
        registry.register(VTMetaBlocks.SENSOR_CASING);
        registry.register(VTMetaBlocks.FIELD_GEN_CASING);
        registry.register(VTMetaBlocks.BLACK_HOLE_BLOCK);
        registry.register(VTMetaBlocks.QUBIT_PIPE_BASIC);
        registry.register(VTMetaBlocks.QUBIT_PIPE_ADVANCED);
        registry.register(VTMetaBlocks.QUBIT_PIPE_QUANTUM);
        event.getRegistry().register(VTMetaBlocks.VT_WIRE_COIL);
    }

    public static IBlockState getCasingState(VTBlockLargeMultiblockCasing.CasingType type, boolean highQuality) {
        if (highQuality && HIGH_QUALITY_CASINGS.containsKey(type)) {
            return HIGH_QUALITY_CASINGS.get(type);
        }
        return NORMAL_CASINGS.get(type);
    }

    // ==================Регистрация блоков типа ItemBlock===//
    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        GTVTLog.info("GTVoidTech debug - Registering Items");
        IForgeRegistry<Item> registry = event.getRegistry();

        registry.register(createItemBlock(VTMetaBlocks.LARGE_MULTIBLOCK_CASING, VariantItemBlock::new));
        registry.register(createItemBlock(VTMetaBlocks.UNIQUE_CASINGS, VariantItemBlock::new));
        registry.register(createItemBlock(VTMetaBlocks.VT_GLASS_CASING, VariantItemBlock::new));
        registry.register(createItemBlock(VTMetaBlocks.ACTIVE_BLOCK_CASING, VariantItemBlock::new));
        registry.register(createItemBlock(VTMetaBlocks.MOTOR_CASING, VariantItemBlock::new));
        registry.register(createItemBlock(VTMetaBlocks.PISTON_CASING, VariantItemBlock::new));
        registry.register(createItemBlock(VTMetaBlocks.PUMP_CASING, VariantItemBlock::new));
        registry.register(createItemBlock(VTMetaBlocks.CONVEYOR_CASING, VariantItemBlock::new));
        registry.register(createItemBlock(VTMetaBlocks.ROBOT_ARM_CASING, VariantItemBlock::new));
        registry.register(createItemBlock(VTMetaBlocks.EMITTER_CASING, VariantItemBlock::new));
        registry.register(createItemBlock(VTMetaBlocks.SENSOR_CASING, VariantItemBlock::new));
        registry.register(createItemBlock(VTMetaBlocks.FIELD_GEN_CASING, VariantItemBlock::new));
        registry.register(createItemBlock(VTMetaBlocks.QUBIT_PIPE_BASIC, ItemBlockPipe::new));
        registry.register(createItemBlock(VTMetaBlocks.QUBIT_PIPE_ADVANCED, ItemBlockPipe::new));
        registry.register(createItemBlock(VTMetaBlocks.QUBIT_PIPE_QUANTUM, ItemBlockPipe::new));
        event.getRegistry().register(createItemBlock(VTMetaBlocks.VT_WIRE_COIL, VariantItemBlock::new));
        if (!VTMetaBlocks.HIGH_QUALITY_CASINGS.isEmpty()) {
            registry.register(createItemBlock(VTMetaBlocks.QUALITY_MULTIBLOCK_CASING, VariantItemBlock::new));
        }
    }

    @SubscribeEvent
    public static void registerMaterials(MaterialEvent event) {
        GTVTLog.info("GTVoidTech debug - Registering Materials");
        VTMaterials.init();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void lateMaterialChanges(PostMaterialEvent event) {
        GTVTLog.info("GTVoidTech debug - Registering Late Material Changers");
        VTMaterials.initChanges();
    }

    @SubscribeEvent
    public static void createMaterialRegistry(MaterialRegistryEvent event) {
        GregTechAPI.materialManager.createRegistry(GTVoidTech.MODID);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void registerRecipes(RegistryEvent.Register<IRecipe> event) {
        GTVTLog.info("GTVoidTech debug - Registering Recipes");
        VTRecipes.init();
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
                IPart part = cable.getPart(AEPartLocation.INTERNAL);
                if (part instanceof PartPatternTerminal terminal) {
                    return new ContainerPatternTerminal(player.inventory, terminal);
                }
            }
        }
        return null;
    }

    @SubscribeEvent
    public static void registerEntities(RegistryEvent.Register<net.minecraftforge.fml.common.registry.EntityEntry> event) {
        event.getRegistry().register(
                net.minecraftforge.fml.common.registry.EntityEntryBuilder.create()
                        .entity(ricky.ceu.gtvoidtech.common.entity.EntityCollapsarBlast.class)
                        .id(new net.minecraft.util.ResourceLocation("gtvoidtech", "collapsar_blast"), 1)
                        .name("collapsar_blast")
                        .tracker(1024, 20, true)
                        .build());
    }
}
