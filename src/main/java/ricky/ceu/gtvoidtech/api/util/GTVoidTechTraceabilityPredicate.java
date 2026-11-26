package ricky.ceu.gtvoidtech.api.util;

import gregtech.api.capability.IMufflerHatch;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.metatileentity.multiblock.MultiblockControllerBase;
import gregtech.api.pattern.TraceabilityPredicate;

/**
 * VT-specific MultiblockAbility + helpers for structure patterns.
 */
@SuppressWarnings("unused")
public final class GTVoidTechTraceabilityPredicate {

    private GTVoidTechTraceabilityPredicate() {}

    /** Только бронзовый steam muffler */
    public static final MultiblockAbility<IMufflerHatch> BRONZE_MUFFLER_ABILITY =
            new MultiblockAbility<>("vt_bronze_muffler");

    /** Только стальной steam muffler */
    public static final MultiblockAbility<IMufflerHatch> STEEL_MUFFLER_ABILITY =
            new MultiblockAbility<>("vt_steel_muffler");

    @SafeVarargs
    public static TraceabilityPredicate vt_abilities(MultiblockAbility<?>... abilities) {
        return MultiblockControllerBase.abilities(abilities);
    }
}
