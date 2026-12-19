package ricky.ceu.gtvoidtech.common.metatileentities.machines.hif;

import static gregtech.api.metatileentity.multiblock.MultiblockControllerBase.*;
import static gregtech.common.blocks.MetaBlocks.WIRE_COIL;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;

import org.jetbrains.annotations.NotNull;

import gregtech.api.GTValues;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.pattern.MultiblockShapeInfo;
import gregtech.api.pattern.TraceabilityPredicate;
import gregtech.common.blocks.BlockWireCoil;
import gregtech.common.blocks.MetaBlocks;
import gregtech.common.metatileentities.MetaTileEntities;

import ricky.ceu.gtvoidtech.api.util.GTVoidTechTraceabilityPredicate;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockUniqueCasings;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockWireCoil;
import ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities;

public final class HIFStructure {

    private HIFStructure() {}

    public static @NotNull BlockPattern create(@NotNull VTHotIsostaticFurnace controller,
                                               @NotNull TraceabilityPredicate selfPredicate) {
        return FactoryBlockPattern.start()
                .aisle("CCCCC", "CGGGC", "CGGGC", "CGGGC", "CCCCC")
                .aisle("CCCCC", "GKKKG", "G###G", "GKKKG", "CCCCC")
                .aisle("CCCCC", "GKPKG", "G#H#G", "GKPKG", "CCCCC")
                .aisle("CCCCC", "GKKKG", "G###G", "GKKKG", "CCCCC")
                .aisle("CCSCC", "CGGGC", "CGGGC", "CGGGC", "CCCCC")
                .where('S', selfPredicate)
                .where('C', GTVoidTechTraceabilityPredicate.hifPressureCasings()
                        .setMinGlobalLimited(40)
                        .or(controller.autoAbilities(true, true, true, true, true, true, false))
                        .or(abilities(GTVoidTechTraceabilityPredicate.FILTER_HATCH_ABILITY).setMaxGlobalLimited(1)))
                .where('G', states(getGlassState()))
                .where('H', states(getHydraulicPressState()))
                .where('P', states(getPressPipeState()))
                .where('K', GTVoidTechTraceabilityPredicate.minTempCoils(HIFChamberHandler.GRAPHITE_COIL_TEMP))
                .where('#', air())
                .build();
    }

    public static List<MultiblockShapeInfo> buildMatchingShapes() {
        ArrayList<MultiblockShapeInfo> shapeInfo = new ArrayList<>();
        IBlockState[] casingTiers = GTVoidTechTraceabilityPredicate.getHIFPressureCasings();

        IBlockState[] coils = {
                VTMetaBlocks.VT_WIRE_COIL.getState(VTBlockWireCoil.CoilType.GRAPHITE_COIL),
                WIRE_COIL.getState(BlockWireCoil.CoilType.RTM_ALLOY),
                WIRE_COIL.getState(BlockWireCoil.CoilType.HSS_G),
                WIRE_COIL.getState(BlockWireCoil.CoilType.NAQUADAH),
                WIRE_COIL.getState(BlockWireCoil.CoilType.TRINIUM),
                WIRE_COIL.getState(BlockWireCoil.CoilType.TRITANIUM)
        };

        for (int i = 0; i < casingTiers.length; i++) {
            IBlockState casing = casingTiers[i];
            IBlockState coil = coils[Math.min(i, coils.length - 1)];

            MultiblockShapeInfo.Builder builder = MultiblockShapeInfo.builder()
                    .aisle("CCCCC", "CGGGC", "CGGGC", "CGGGC", "CCCCC")
                    .aisle("CCCCC", "GKKKG", "G###G", "GKKKG", "CCCCC")
                    .aisle("CCCCC", "GKPKG", "G#H#G", "GKPKG", "CCCCC")
                    .aisle("CCCCC", "GKKKG", "G###G", "GKKKG", "CCCCC")
                    .aisle("EISOF", "CGGGC", "CGGGC", "CGGGC", "CMCCC")
                    .where('S', VTMetaTileEntities.HOT_ISOSTATIC_FURNACE, EnumFacing.SOUTH)
                    .where('C', casing)
                    .where('G', getGlassState())
                    .where('H', getHydraulicPressState())
                    .where('P', getPressPipeState())
                    .where('K', coil)
                    .where('#', Blocks.AIR.getDefaultState())
                    .where('E', MetaTileEntities.ENERGY_INPUT_HATCH[GTValues.LV + Math.min(i, 4)], EnumFacing.SOUTH)
                    .where('I', MetaTileEntities.ITEM_IMPORT_BUS[GTValues.LV], EnumFacing.SOUTH)
                    .where('O', MetaTileEntities.ITEM_EXPORT_BUS[GTValues.LV], EnumFacing.SOUTH)
                    .where('F', MetaTileEntities.FLUID_IMPORT_HATCH[GTValues.LV], EnumFacing.SOUTH)
                    .where('M', MetaTileEntities.MAINTENANCE_HATCH, EnumFacing.SOUTH);

            shapeInfo.add(builder.build());
        }
        return shapeInfo;
    }

    private static IBlockState getGlassState() {
        return MetaBlocks.TRANSPARENT_CASING.getDefaultState();
    }

    private static IBlockState getHydraulicPressState() {
        return VTMetaBlocks.UNIQUE_CASINGS.getState(VTBlockUniqueCasings.CasingType.HYDRAULIC_PRESS);
    }

    private static IBlockState getPressPipeState() {
        return VTMetaBlocks.UNIQUE_CASINGS.getState(VTBlockUniqueCasings.CasingType.PRESS_PIPE);
    }
}
