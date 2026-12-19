package ricky.ceu.gtvoidtech.common.metatileentities.machines.hif;

import net.minecraftforge.fluids.FluidStack;

import org.jetbrains.annotations.Nullable;

import gregtech.api.capability.IMultipleTankHandler;
import gregtech.api.unification.material.Materials;

import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;

public enum HIFGasProfile {

    NONE("None", 1.0, 0),
    NITROGEN("Nitrogen", 1.0, 85),
    ARGON("Argon", 1.25, 100),
    HI_PRESSURE_ARGON("High-Pressure Argon", 1.4, 100),
    HELIUM("Helium", 1.6, 100),
    XENON("Xenon", 1.8, 100);

    public final String displayName;
    public final double thermalMultiplier;
    public final int maxGasPurity;

    HIFGasProfile(String displayName, double thermalMultiplier, int maxGasPurity) {
        this.displayName = displayName;
        this.thermalMultiplier = thermalMultiplier;
        this.maxGasPurity = maxGasPurity;
    }

    @Nullable
    public FluidStack getFluid(int amount) {
        switch (this) {
            case HI_PRESSURE_ARGON:
                return VTMaterials.HiPressureArgon.getFluid(amount);
            case ARGON:
                return Materials.Argon.getFluid(amount);
            case HELIUM:
                return Materials.Helium.getFluid(amount);
            case XENON:
                return Materials.Xenon.getFluid(amount);
            case NITROGEN:
                return Materials.Nitrogen.getFluid(amount);
            default:
                return null;
        }
    }

    public static HIFGasProfile detectFromTanks(@Nullable IMultipleTankHandler inputs) {
        if (inputs == null) return NONE;
        for (int i = 0; i < inputs.getTanks(); i++) {
            FluidStack fs = inputs.getTankAt(i).getFluid();
            if (fs == null || fs.amount <= 0) continue;
            if (fs.isFluidEqual(VTMaterials.HiPressureArgon.getFluid(1))) return HI_PRESSURE_ARGON;
            if (fs.isFluidEqual(Materials.Argon.getFluid(1))) return ARGON;
            if (fs.isFluidEqual(Materials.Helium.getFluid(1))) return HELIUM;
            if (fs.isFluidEqual(Materials.Xenon.getFluid(1))) return XENON;
            if (fs.isFluidEqual(Materials.Nitrogen.getFluid(1))) return NITROGEN;
        }
        return NONE;
    }
}
