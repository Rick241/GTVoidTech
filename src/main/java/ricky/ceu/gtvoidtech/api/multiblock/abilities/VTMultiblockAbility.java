package ricky.ceu.gtvoidtech.api.multiblock.abilities;

import gregtech.api.capability.IMufflerHatch;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

import ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class VTMultiblockAbility<T> {
    public static final Map<VTMultiblockAbility<?>, List<VTMetaTileEntities>> REGISTRY = new Object2ObjectOpenHashMap<>();

    public static final VTMultiblockAbility<IMufflerHatch> BRONZE_MUFFLER = vt_ability(
            "bronze_muffler", IMufflerHatch.class);



    private final String name;

    private final Class<T> clazz;

    public VTMultiblockAbility(String name, Class<T> clazz) {
        this.name = name.toLowerCase();
        this.clazz = clazz;
    }

    @Override
    public String toString() {
        return name;
    }

    public static <R> VTMultiblockAbility<R> vt_ability(String name, Class<R> clazz) {
        return new VTMultiblockAbility<>(name, clazz);
    }
/*
    public static void registerMultiblockAbility(VTMultiblockAbility<?> vt_ability, VTMetaTileEntities part) {
        if (!REGISTRY.containsKey(vt_ability)) {
            REGISTRY.put(vt_ability, new ArrayList<>());
        }
        REGISTRY.get(vt_ability).add(part);
    }*/
}
