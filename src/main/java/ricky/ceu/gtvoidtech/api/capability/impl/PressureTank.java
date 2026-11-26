package ricky.ceu.gtvoidtech.api.capability.impl;

import java.util.function.Supplier;

import gregtech.api.capability.impl.NotifiableFluidTank;
import gregtech.api.metatileentity.MetaTileEntity;

public class PressureTank extends NotifiableFluidTank {

    private final boolean isExport;
    private final Supplier<Integer> supplyAmount;

    public PressureTank(int capacity, MetaTileEntity entityToNotify, boolean isExport, boolean isExport1,
                        Supplier<Integer> supplyAmount) {
        super(capacity, entityToNotify, isExport);

        this.isExport = isExport1;
        this.supplyAmount = supplyAmount;
    }
}
