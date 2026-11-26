package ricky.ceu.gtvoidtech.api.multiblock;

import org.jetbrains.annotations.NotNull;

public interface IPressureTank {

    int pressure();

    int pressureMaxValue();

    @NotNull
    String tankName();
}
