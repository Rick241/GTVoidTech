package ricky.ceu.gtvoidtech.common.metatileentities.machines.massSpectrometr;

import static gregtech.api.metatileentity.multiblock.MultiblockControllerBase.*;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;

import org.jetbrains.annotations.NotNull;

import gregtech.api.GTValues;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.pattern.MultiblockShapeInfo;
import gregtech.api.pattern.TraceabilityPredicate;
import gregtech.common.blocks.BlockGlassCasing;
import gregtech.common.blocks.BlockWireCoil;
import gregtech.common.blocks.MetaBlocks;
import gregtech.common.metatileentities.MetaTileEntities;

import gregicality.multiblocks.common.block.GCYMMetaBlocks;
import gregicality.multiblocks.common.block.blocks.BlockUniqueCasing;

import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;
import ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities;

public final class MassSpectrometerStructure {

    private MassSpectrometerStructure() {}

    public static @NotNull BlockPattern create(@NotNull TraceabilityPredicate selfPredicate) {
        return FactoryBlockPattern.start()
                // Z = 0 (верхняя дуга J — магнитный секторный анализатор)
                .aisle("    CCCCC ", "    MMMMM ", "    CCCCC ", "          ", "          ")
                // Z = 1 (поворот вакуумного канала под 90°)
                .aisle("    CCCCC ", "    GWWWG ", "    MMMMM ", "    CCCCC ", "          ")
                // Z = 2 (основная разгонная труба + внутренняя полость ### + детектор справа)
                .aisle("CCCCCCCCCC", "CPGGW###GC", "CPGGW###GC", "CCCCCCCCCC", "       VC ")
                // Z = 3 (передний ряд вакуумной трубы и входной узел слева)
                .aisle("CCCCCCCCCC", "CPGGGGGGGC", "CPGGGGGGGC", "CCCCCCCCCC", "       VC ")
                // Z = 4 (лицевая панель: слева ионизатор, справа терминал детектора с контроллером S)
                .aisle("CCC    CSC", "CCC    CCC", "CCC    CCC", "CCC    CCC", "          ")
                .where('S', selfPredicate)
                .where('C', states(getSpectrometerCasingState())
                        .setMinGlobalLimited(65)
                        .or(abilities(MultiblockAbility.IMPORT_ITEMS).setMinGlobalLimited(1).setMaxGlobalLimited(2))
                        .or(abilities(MultiblockAbility.EXPORT_ITEMS).setMinGlobalLimited(1).setMaxGlobalLimited(2))
                        .or(abilities(MultiblockAbility.IMPORT_FLUIDS).setMinGlobalLimited(1).setMaxGlobalLimited(2))
                        .or(abilities(MultiblockAbility.INPUT_ENERGY).setMinGlobalLimited(1).setMaxGlobalLimited(2))
                        .or(abilities(MultiblockAbility.MAINTENANCE_HATCH).setExactLimit(1))
                        .or(abilities(MultiblockAbility.COMPUTATION_DATA_RECEPTION).setExactLimit(1)))
                .where('M', states(getMagneticSectorCasingState()))
                .where('P', states(getSpectrometerCasingState()))
                .where('W', states(getCoilState()))
                .where('G', states(getGlassState()))
                .where('V', states(getVentState()))
                .where('#', air())
                .where(' ', any())
                .build();
    }

    public static List<MultiblockShapeInfo> buildMatchingShapes() {
        List<MultiblockShapeInfo> shapes = new ArrayList<>();
        MultiblockShapeInfo shapeInfo = MultiblockShapeInfo.builder()
                .aisle("    CCCCC ", "    MMMMM ", "    CCCCC ", "          ", "          ")
                .aisle("    CCCCC ", "    GWWWG ", "    MMMMM ", "    CCCCC ", "          ")
                .aisle("CCCCCCCCCC", "CPGGW###GC", "CPGGW###GC", "CCCCCCCCCC", "       VC ")
                .aisle("CCCCCCCCCC", "CPGGGGGGGC", "CPGGGGGGGC", "CCCCCCCCCC", "       VC ")
                .aisle("IFK    ESO", "CCC    DCO", "CCC    CCC", "CCC    CCC", "          ")
                .where('S', VTMetaTileEntities.MASS_SPECTROMETER, EnumFacing.SOUTH)
                .where('C', getSpectrometerCasingState())
                .where('M', getMagneticSectorCasingState())
                .where('P', getSpectrometerCasingState())
                .where('W', getCoilState())
                .where('G', getGlassState())
                .where('V', getVentState())
                .where('I', MetaTileEntities.ITEM_IMPORT_BUS[GTValues.UV], EnumFacing.SOUTH)
                .where('F', MetaTileEntities.FLUID_IMPORT_HATCH[GTValues.UV], EnumFacing.SOUTH)
                .where('K', MetaTileEntities.MAINTENANCE_HATCH, EnumFacing.SOUTH)
                .where('E', MetaTileEntities.ENERGY_INPUT_HATCH[GTValues.UV], EnumFacing.SOUTH)
                .where('O', MetaTileEntities.ITEM_EXPORT_BUS[GTValues.UV], EnumFacing.SOUTH)
                .where('D', MetaTileEntities.OPTICAL_DATA_HATCH_RECEIVER, EnumFacing.SOUTH)
                .where('#', Blocks.AIR.getDefaultState())
                .build();
        shapes.add(shapeInfo);
        return shapes;
    }

    public static IBlockState getSpectrometerCasingState() {
        return VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getState(
                VTBlockLargeMultiblockCasing.CasingType.SPECTROMETER_CASING);
    }

    public static IBlockState getMagneticSectorCasingState() {
        return VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getState(
                VTBlockLargeMultiblockCasing.CasingType.MAGNETIC_SECTOR_CASING);
    }

    public static IBlockState getCoilState() {
        return MetaBlocks.WIRE_COIL.getState(BlockWireCoil.CoilType.TRINIUM);
    }

    public static IBlockState getGlassState() {
        return MetaBlocks.TRANSPARENT_CASING.getState(BlockGlassCasing.CasingType.FUSION_GLASS);
    }

    public static IBlockState getVentState() {
        return GCYMMetaBlocks.UNIQUE_CASING.getState(BlockUniqueCasing.UniqueCasingType.HEAT_VENT);
    }
}
