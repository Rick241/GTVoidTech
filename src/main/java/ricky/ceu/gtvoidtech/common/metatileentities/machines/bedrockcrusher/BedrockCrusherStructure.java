package ricky.ceu.gtvoidtech.common.metatileentities.machines.bedrockcrusher;

import gregtech.api.metatileentity.multiblock.MultiblockControllerBase;
import gregtech.api.pattern.TraceabilityPredicate;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;

import org.jetbrains.annotations.NotNull;

import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.unification.material.Materials;
import gregtech.common.blocks.BlockBoilerCasing;
import gregtech.common.blocks.BlockMultiblockCasing;
import gregtech.common.blocks.BlockTurbineCasing;
import gregtech.common.blocks.MetaBlocks;

import ricky.ceu.gtvoidtech.api.util.GTVoidTechTraceabilityPredicate;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;
import ricky.ceu.gtvoidtech.common.metatileentities.hatch.MTEVoidRiftScanner;

import static gregtech.api.metatileentity.multiblock.MultiblockControllerBase.*;

/**
 * Structure pattern + local predicates for {@link VTBedrockCrusher}.
 */
public final class BedrockCrusherStructure {

    private BedrockCrusherStructure() {}

    public static BlockPattern create(TraceabilityPredicate selfPredicate) {
        return FactoryBlockPattern.start()
                .aisle("     ", "F   F", "KOEIC", "FVVVF", "FCCCF", "FCCCF", "FCCCF", "FCCCF", "FVVVF", "CCCCC")
                .aisle("  Q  ", "  C  ", "CCCCC", "VACAV", "CACAC", "CACAC", "CCCCC", "CPPPC", "VAAAV", "CCCCC")
                .aisle(" Q Q ", " C C ", "CCRCC", "VCGCV", "CCGCC", "CCGCC", "CCGCC", "CPGPC", "VAGAV", "CCCCC")
                .aisle("  Q  ", "  C  ", "CCCCC", "VACAV", "CACAC", "CACAC", "CCCCC", "CPPPC", "VAAAV", "CCCCC")
                .aisle("     ", "F   F", "CCSNC", "FVVVF", "FCCCF", "FCCCF", "FCCCF", "FCCCF", "FVVVF", "CCCCC")
                .where('S', selfPredicate)
                .where('C', states(crusherCasing()))
                .where('F', frames(Materials.Steel))
                .where('V', states(grates()))
                .where('G', states(steelGearbox()))
                .where('P', states(steelPipes()))
                .where('A', TraceabilityPredicate.AIR)
                .where('Q', blocks(Blocks.BEDROCK, Blocks.BEDROCK))
                .where(' ', TraceabilityPredicate.ANY)
                .where('O', abilities(MultiblockAbility.EXPORT_ITEMS))
                .where('I', abilities(MultiblockAbility.IMPORT_FLUIDS))
                .where('E', abilities(MultiblockAbility.INPUT_ENERGY))
                .where('K', abilities(MultiblockAbility.MAINTENANCE_HATCH))
                .where('N', GTVoidTechTraceabilityPredicate.motorCasings())
                .where('R', abilities(MTEVoidRiftScanner.VOID_RIFT_SCANNER_ABILITY).setExactLimit(1))
                .build();
    }


    private static IBlockState crusherCasing() {
        return VTMetaBlocks.LARGE_MULTIBLOCK_CASING
                .getState(VTBlockLargeMultiblockCasing.CasingType.BEDROCK_CRUSHER_CASING);
    }

    private static IBlockState grates() {
        return MetaBlocks.MULTIBLOCK_CASING.getState(
                BlockMultiblockCasing.MultiblockCasingType.GRATE_CASING);
    }

    private static IBlockState steelGearbox() {
        return MetaBlocks.TURBINE_CASING.getState(
                BlockTurbineCasing.TurbineCasingType.STEEL_GEARBOX);
    }

    private static IBlockState steelPipes() {
        return MetaBlocks.BOILER_CASING.getState(
                BlockBoilerCasing.BoilerCasingType.STEEL_PIPE);
    }
}