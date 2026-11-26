package ricky.ceu.gtvoidtech.api.util;

import gregtech.api.capability.IMufflerHatch;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.pattern.TraceabilityPredicate;
import gregtech.api.metatileentity.multiblock.MultiblockControllerBase;

@SuppressWarnings("unused")
public class GTVoidTechTraceabilityPredicate {

    public GTVoidTechTraceabilityPredicate() {}

    public static final MultiblockAbility<IMufflerHatch> BRONZE_MUFFLER_ABILITY =
            new MultiblockAbility<>("vt_bronze_muffler");

    public static TraceabilityPredicate vt_abilities(MultiblockAbility<IMufflerHatch>... abilities) {
        return MultiblockControllerBase.abilities(abilities);
    }
}
