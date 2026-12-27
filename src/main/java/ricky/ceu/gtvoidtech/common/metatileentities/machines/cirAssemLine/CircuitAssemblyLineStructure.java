package ricky.ceu.gtvoidtech.common.metatileentities.machines.cirAssemLine;

import static gregtech.api.metatileentity.multiblock.MultiblockControllerBase.*;
import static gregtech.api.util.RelativeDirection.*;

import net.minecraft.block.state.IBlockState;

import org.jetbrains.annotations.NotNull;

import gregtech.api.GTValues;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.pattern.TraceabilityPredicate;
import gregtech.common.blocks.BlockGlassCasing;
import gregtech.common.blocks.BlockMetalCasing;
import gregtech.common.blocks.BlockMultiblockCasing;
import gregtech.common.blocks.MetaBlocks;
import gregtech.common.metatileentities.MetaTileEntities;

import ricky.ceu.gtvoidtech.api.metatileentity.multiblock.VTMultiblockAbility;
import ricky.ceu.gtvoidtech.api.util.GTVoidTechTraceabilityPredicate;

public final class CircuitAssemblyLineStructure {

    private CircuitAssemblyLineStructure() {}

    public static @NotNull BlockPattern create(@NotNull VTCircuitAssemblyLine controller,
                                               @NotNull TraceabilityPredicate selfPredicate) {
        TraceabilityPredicate qubitAbility = abilities(VTMultiblockAbility.INPUT_QUBIT).setMaxGlobalLimited(2);
        TraceabilityPredicate computationAbility = abilities(MultiblockAbility.COMPUTATION_DATA_RECEPTION)
                .setMaxGlobalLimited(1);

        TraceabilityPredicate steelCasingPredicate = states(getSteelCasingState())
                .or(controller.autoAbilities(false, true, false, false, false, false, false))
                .or(abilities(MultiblockAbility.IMPORT_FLUIDS).setMaxGlobalLimited(3))
                .or(qubitAbility)
                .or(computationAbility);

        TraceabilityPredicate roofCasingPredicate = states(getSteelCasingState())
                .or(abilities(MultiblockAbility.INPUT_ENERGY)
                        .setMinGlobalLimited(1)
                        .setMaxGlobalLimited(3));

        TraceabilityPredicate componentCasingPredicate = GTVoidTechTraceabilityPredicate.motorCasings()
                .or(GTVoidTechTraceabilityPredicate.robotArmCasings());

        TraceabilityPredicate inputBusOrSteel = metaTileEntities(MetaTileEntities.ITEM_IMPORT_BUS[GTValues.ULV])
                .setMinGlobalLimited(1).setMaxGlobalLimited(16)
                .or(steelCasingPredicate);

        TraceabilityPredicate glassOrSteel = states(MetaBlocks.TRANSPARENT_CASING
                .getState(BlockGlassCasing.CasingType.LAMINATED_GLASS))
                        .or(steelCasingPredicate);

        TraceabilityPredicate lineOrControl = states(MetaBlocks.MULTIBLOCK_CASING
                .getState(BlockMultiblockCasing.MultiblockCasingType.ASSEMBLY_LINE_CASING))
                        .or(states(MetaBlocks.MULTIBLOCK_CASING
                                .getState(BlockMultiblockCasing.MultiblockCasingType.ASSEMBLY_CONTROL)));

        TraceabilityPredicate airOrSteel = any().or(steelCasingPredicate);

        return FactoryBlockPattern.start(RIGHT, UP, FRONT)
                .aisle(
                        "CCCCC",
                        "CCSCC",
                        "CFFFC",
                        "CFFFC",
                        "CCCCC",
                        " YYY ")
                .aisle(
                        "PXXXP",
                        "GMXMG",
                        "L I L",
                        "L A L",
                        "C A C",
                        "YYYYY")
                .setRepeatable(4, 16)
                .aisle(
                        "CCCCC",
                        "CCOCC",
                        "CCCCC",
                        "CCCCC",
                        "CCCCC",
                        " YYY ")
                .where('S', selfPredicate)
                .where('C', steelCasingPredicate)
                .where('Y', roofCasingPredicate)
                .where('X', states(MetaBlocks.MULTIBLOCK_CASING
                        .getState(BlockMultiblockCasing.MultiblockCasingType.ASSEMBLY_CONTROL)))
                .where('M', lineOrControl)
                .where('G', states(MetaBlocks.MULTIBLOCK_CASING
                        .getState(BlockMultiblockCasing.MultiblockCasingType.GRATE_CASING)))
                .where('F', states(MetaBlocks.TRANSPARENT_CASING
                        .getState(BlockGlassCasing.CasingType.LAMINATED_GLASS)))
                .where('L', glassOrSteel)
                .where('A', airOrSteel)
                .where('P', inputBusOrSteel)
                .where('O', metaTileEntities(MetaTileEntities.ITEM_EXPORT_BUS[GTValues.ULV]))
                .where('I', componentCasingPredicate)
                .where(' ', any())
                .build();
    }

    public static IBlockState getSteelCasingState() {
        return MetaBlocks.METAL_CASING.getState(BlockMetalCasing.MetalCasingType.STEEL_SOLID);
    }
}
