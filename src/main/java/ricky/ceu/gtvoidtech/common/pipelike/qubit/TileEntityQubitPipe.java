package ricky.ceu.gtvoidtech.common.pipelike.qubit;

import gregtech.api.pipenet.tile.TileEntityPipeBase;

public class TileEntityQubitPipe extends TileEntityPipeBase<QubitPipeType, QubitPipeProperties> {

    @Override
    public Class<QubitPipeType> getPipeTypeClass() {
        return QubitPipeType.class;
    }

    @Override
    public boolean supportsTicking() {
        return false;
    }

    public int getMaxQubitPerTick() {
        QubitPipeProperties props = getNodeData();
        return props != null ? props.getMaxQubitPerTick() : 0;
    }
}
