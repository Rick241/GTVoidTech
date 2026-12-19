package ricky.ceu.gtvoidtech.api.capability;

import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;

public interface IVoidRiftScanner {
    boolean scanBelow();
    int getBedrockLayersBelow();
    boolean hasVoidBreach();
    @Nullable BlockPos getTopBedrockPos();
    BlockPos getPos();
}