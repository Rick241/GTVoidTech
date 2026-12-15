package ricky.ceu.gtvoidtech.common.pipelike.qubit;

import net.minecraft.nbt.NBTTagCompound;

import gregtech.api.pipenet.PipeNet;
import gregtech.api.pipenet.WorldPipeNet;

public class QubitPipeNet extends PipeNet<QubitPipeProperties> {

    public QubitPipeNet(WorldPipeNet<QubitPipeProperties, ? extends PipeNet<QubitPipeProperties>> world) {
        super(world);
    }

    @Override
    protected void writeNodeData(QubitPipeProperties nodeData, NBTTagCompound tagCompound) {
        tagCompound.setInteger("MaxQubitPerTick", nodeData.getMaxQubitPerTick());
    }

    @Override
    protected QubitPipeProperties readNodeData(NBTTagCompound tagCompound) {
        return new QubitPipeProperties(tagCompound.getInteger("MaxQubitPerTick"));
    }
}
