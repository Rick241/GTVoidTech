package ricky.ceu.gtvoidtech.common.block;

import java.util.Objects;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMapperBase;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import net.minecraftforge.registries.IForgeRegistry;
import org.jetbrains.annotations.NotNull;

import gregtech.common.blocks.MetaBlocks;

import ricky.ceu.gtvoidtech.api.GTApi;
import ricky.ceu.gtvoidtech.api.render.QubitPipeRenderer;
import ricky.ceu.gtvoidtech.common.block.blocks.*;
import ricky.ceu.gtvoidtech.common.pipelike.qubit.BlockQubitPipe;
import ricky.ceu.gtvoidtech.common.pipelike.qubit.QubitPipeType;
import ricky.ceu.gtvoidtech.common.tileentity.TileEntityBlackHole;

public class VTMetaBlocks {

    public static final java.util.Map<VTBlockLargeMultiblockCasing.CasingType, IBlockState> NORMAL_CASINGS = new java.util.EnumMap<>(VTBlockLargeMultiblockCasing.CasingType.class);
    public static final java.util.Map<VTBlockLargeMultiblockCasing.CasingType, IBlockState> HIGH_QUALITY_CASINGS = new java.util.EnumMap<>(VTBlockLargeMultiblockCasing.CasingType.class);


    // Основные классы с блоками
    public static VTBlockLargeMultiblockCasing LARGE_MULTIBLOCK_CASING;
    public static VTBlockQualityMultiblockCasing QUALITY_MULTIBLOCK_CASING;


    public static VTBlockUniqueCasings UNIQUE_CASINGS;
    public static VTActiveBlockCasing ACTIVE_BLOCK_CASING;
    public static VTBlockLargeMultiblockCasing VDA_CASING;

    // Qubit pipes
    public static BlockQubitPipe QUBIT_PIPE_BASIC;
    public static BlockQubitPipe QUBIT_PIPE_ADVANCED;
    public static BlockQubitPipe QUBIT_PIPE_QUANTUM;

    // Новые блоки стекла
    public static VTBlockGlassCasing VT_GLASS_CASING;

    // Компонентные блоки
    public static BlockMotorCasing MOTOR_CASING;
    public static BlockPistonCasing PISTON_CASING;
    public static BlockPumpCasing PUMP_CASING;
    public static BlockConveyorCasing CONVEYOR_CASING;
    public static BlockRobotArmCasing ROBOT_ARM_CASING;
    public static BlockEmitterCasing EMITTER_CASING;
    public static BlockSensorCasing SENSOR_CASING;
    public static BlockFieldGenCasing FIELD_GEN_CASING;
    // Каркасы
    public static VTBlockLargeMultiblockCasing TRINIUM_CASING;
    public static VTBlockLargeMultiblockCasing TRITANIUM_CASING;
    public static VTBlockLargeMultiblockCasing SPECTROMETER_CASING;
    public static VTBlockLargeMultiblockCasing MAGNETIC_SECTOR_CASING;
    public static BlockBlackHole BLACK_HOLE_BLOCK;

    public static VTBlockLargeMultiblockCasing HYPER_PLASMA_CASING;

    public static VTBlockWireCoil VT_WIRE_COIL;
    // Блок Абразивной пыли
    public static BlockAbrasiveCloud ABRAZIVE_CLOUD_BLOCK;

    public static void processAndRegisterCasings(net.minecraftforge.registries.IForgeRegistry<Block> registry) {
        registry.register(LARGE_MULTIBLOCK_CASING);
        boolean hasAnyHighQuality = false;

        for (VTBlockLargeMultiblockCasing.CasingType type : VTBlockLargeMultiblockCasing.CasingType.values()) {
            NORMAL_CASINGS.put(type, LARGE_MULTIBLOCK_CASING.getState(type));

            if (type.hasQuality() && type.isQuality()) {
                VTBlockQualityMultiblockCasing.QualityCasingType qType =
                        VTBlockQualityMultiblockCasing.QualityCasingType.valueOf(type.name());
                IBlockState qState = QUALITY_MULTIBLOCK_CASING
                        .getState(qType)
                        .withProperty(VTBlockQualityMultiblockCasing.QUALITY, true);
                HIGH_QUALITY_CASINGS.put(type, qState);
                hasAnyHighQuality = true;
            }
        }

        if (hasAnyHighQuality) {
            registry.register(QUALITY_MULTIBLOCK_CASING);
        }
    }


    public static void init() {

        // Карты для быстрого получения IBlockState / ItemStack по CasingType


        LARGE_MULTIBLOCK_CASING = new VTBlockLargeMultiblockCasing();
        LARGE_MULTIBLOCK_CASING.setRegistryName("large_multiblock_casing");

        QUALITY_MULTIBLOCK_CASING = new VTBlockQualityMultiblockCasing();
        QUALITY_MULTIBLOCK_CASING.setRegistryName("quality_multiblock_casing");


        // Qubit pipes
        QUBIT_PIPE_BASIC = new BlockQubitPipe(QubitPipeType.BASIC);
        QUBIT_PIPE_BASIC.setRegistryName("qubit_pipe_basic");
        QUBIT_PIPE_BASIC.setTranslationKey("qubit_pipe_basic");

        QUBIT_PIPE_ADVANCED = new BlockQubitPipe(QubitPipeType.ADVANCED);
        QUBIT_PIPE_ADVANCED.setRegistryName("qubit_pipe_advanced");
        QUBIT_PIPE_ADVANCED.setTranslationKey("qubit_pipe_advanced");

        QUBIT_PIPE_QUANTUM = new BlockQubitPipe(QubitPipeType.QUANTUM);
        QUBIT_PIPE_QUANTUM.setRegistryName("qubit_pipe_quantum");
        QUBIT_PIPE_QUANTUM.setTranslationKey("qubit_pipe_quantum");

        LARGE_MULTIBLOCK_CASING = new VTBlockLargeMultiblockCasing();
        LARGE_MULTIBLOCK_CASING.setRegistryName("large_multiblock_casing");

        UNIQUE_CASINGS = new VTBlockUniqueCasings();
        UNIQUE_CASINGS.setRegistryName("unique_casing");

        VT_GLASS_CASING = new VTBlockGlassCasing();
        VT_GLASS_CASING.setRegistryName("vt_glass_casing");

        MOTOR_CASING = new BlockMotorCasing();
        MOTOR_CASING.setRegistryName("motor_casing");
        MOTOR_CASING.setCreativeTab(GTApi.TAB_VT);

        PISTON_CASING = new BlockPistonCasing();
        PISTON_CASING.setRegistryName("piston_casing");
        PISTON_CASING.setCreativeTab(GTApi.TAB_VT);

        PUMP_CASING = new BlockPumpCasing();
        PUMP_CASING.setRegistryName("pump_casing");
        PUMP_CASING.setCreativeTab(GTApi.TAB_VT);

        CONVEYOR_CASING = new BlockConveyorCasing();
        CONVEYOR_CASING.setRegistryName("conveyor_casing");
        CONVEYOR_CASING.setCreativeTab(GTApi.TAB_VT);

        ROBOT_ARM_CASING = new BlockRobotArmCasing();
        ROBOT_ARM_CASING.setRegistryName("robot_arm_casing");
        ROBOT_ARM_CASING.setCreativeTab(GTApi.TAB_VT);

        EMITTER_CASING = new BlockEmitterCasing();
        EMITTER_CASING.setRegistryName("emitter_casing");
        EMITTER_CASING.setCreativeTab(GTApi.TAB_VT);

        SENSOR_CASING = new BlockSensorCasing();
        SENSOR_CASING.setRegistryName("sensor_casing");
        SENSOR_CASING.setCreativeTab(GTApi.TAB_VT);

        FIELD_GEN_CASING = new BlockFieldGenCasing();
        FIELD_GEN_CASING.setRegistryName("field_gen_casing");
        FIELD_GEN_CASING.setCreativeTab(GTApi.TAB_VT);

        ABRAZIVE_CLOUD_BLOCK = new BlockAbrasiveCloud();
        ABRAZIVE_CLOUD_BLOCK.setRegistryName("block_abrazive_cloud");
        ABRAZIVE_CLOUD_BLOCK.setCreativeTab(GTApi.TAB_VT);

        TRINIUM_CASING = new VTBlockLargeMultiblockCasing();
        TRINIUM_CASING.setRegistryName("trinium_casing");
        TRINIUM_CASING.setCreativeTab(GTApi.TAB_VT);

        TRITANIUM_CASING = new VTBlockLargeMultiblockCasing();
        TRITANIUM_CASING.setRegistryName("tritanium_casing");
        TRITANIUM_CASING.setCreativeTab(GTApi.TAB_VT);

        ACTIVE_BLOCK_CASING = new VTActiveBlockCasing();
        ACTIVE_BLOCK_CASING.setRegistryName("active_component_casing");
        ACTIVE_BLOCK_CASING.setCreativeTab(GTApi.TAB_VT);

        SPECTROMETER_CASING = new VTBlockLargeMultiblockCasing();
        SPECTROMETER_CASING.setRegistryName("spectrometer_casing");
        SPECTROMETER_CASING.setCreativeTab(GTApi.TAB_VT);

        MAGNETIC_SECTOR_CASING = new VTBlockLargeMultiblockCasing();
        MAGNETIC_SECTOR_CASING.setRegistryName("magnetic_sector_casing");
        MAGNETIC_SECTOR_CASING.setCreativeTab(GTApi.TAB_VT);

        VT_WIRE_COIL = new VTBlockWireCoil();
        VT_WIRE_COIL.setRegistryName("vt_wire_coil");

        VDA_CASING = new VTBlockLargeMultiblockCasing();
        VDA_CASING.setRegistryName("vda_casing");
        VDA_CASING.setCreativeTab(GTApi.TAB_VT);

        HYPER_PLASMA_CASING = new VTBlockLargeMultiblockCasing();
        HYPER_PLASMA_CASING.setRegistryName("hyper_plasma_casing");
        HYPER_PLASMA_CASING.setCreativeTab(GTApi.TAB_VT);

        BLACK_HOLE_BLOCK = new BlockBlackHole();

        GameRegistry.registerTileEntity(
                BlockRotatableTierCasing.TileFacing.class,
                new ResourceLocation("gtvoidtech", "tile_facing"));

        GameRegistry.registerTileEntity(
                TileEntityBlackHole.class,
                new ResourceLocation("gtvoidtech", "black_hole"));
    }

    @SideOnly(Side.CLIENT)
    public static void registerItemModels() {
        registerItemModel(LARGE_MULTIBLOCK_CASING);
        registerQualityCasingModels();
        registerItemModel(UNIQUE_CASINGS);
        registerItemModel(VT_GLASS_CASING);
        registerItemModel(ACTIVE_BLOCK_CASING);
        registerItemModel(MOTOR_CASING);
        registerItemModel(PISTON_CASING);
        registerItemModel(PUMP_CASING);
        registerItemModel(CONVEYOR_CASING);
        registerItemModel(ROBOT_ARM_CASING);
        registerItemModel(EMITTER_CASING);
        registerItemModel(SENSOR_CASING);
        registerItemModel(FIELD_GEN_CASING);
        registerItemModel(VT_WIRE_COIL);
        registerItemModel(QUALITY_MULTIBLOCK_CASING);

        BlockQubitPipe[] qubitPipes = {QUBIT_PIPE_BASIC, QUBIT_PIPE_ADVANCED, QUBIT_PIPE_QUANTUM};

        for (BlockQubitPipe pipe : qubitPipes) {
            ModelLoader.setCustomStateMapper(pipe, new StateMapperBase() {

                @Override
                protected @NotNull ModelResourceLocation getModelResourceLocation(@NotNull IBlockState state) {
                    return QubitPipeRenderer.INSTANCE.getModelLocation();
                }
            });
            ModelLoader.setCustomModelResourceLocation(
                    Item.getItemFromBlock(pipe), 0,
                    QubitPipeRenderer.INSTANCE.getModelLocation());
        }
    }

    @SideOnly(Side.CLIENT)
    private static void registerQualityCasingModels() {
        Item item = Item.getItemFromBlock(QUALITY_MULTIBLOCK_CASING);
        for (VTBlockQualityMultiblockCasing.QualityCasingType type : VTBlockQualityMultiblockCasing.QualityCasingType.values()) {
            ModelResourceLocation locFalse = new ModelResourceLocation(
                    QUALITY_MULTIBLOCK_CASING.getRegistryName(),
                    "quality=false,variant=" + type.getName());
            ModelResourceLocation locTrue = new ModelResourceLocation(
                    QUALITY_MULTIBLOCK_CASING.getRegistryName(),
                    "quality=true,variant=" + type.getName());

            ModelLoader.setCustomModelResourceLocation(item, type.ordinal(), locFalse);
            ModelLoader.setCustomModelResourceLocation(item, type.ordinal() | 0x08, locTrue);
        }
    }

    @SideOnly(Side.CLIENT)
    private static void registerItemModel(@NotNull Block block) {
        for (IBlockState state : block.getBlockState().getValidStates()) {
            ModelLoader.setCustomModelResourceLocation(
                    Item.getItemFromBlock(block),
                    block.getMetaFromState(state),
                    new ModelResourceLocation(block.getRegistryName(),
                            MetaBlocks.statePropertiesToString(state.getProperties()))
            );
        }
    }
}
