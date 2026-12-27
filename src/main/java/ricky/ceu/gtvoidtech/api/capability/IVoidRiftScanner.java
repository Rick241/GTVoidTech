package ricky.ceu.gtvoidtech.api.capability;

import javax.annotation.Nullable;

import net.minecraft.util.math.BlockPos;

public interface IVoidRiftScanner {

    boolean scanBelow();

    int getBedrockLayersBelow();

    boolean hasVoidBreach();

    @Nullable
    BlockPos getTopBedrockPos();

    BlockPos getPos();
}
