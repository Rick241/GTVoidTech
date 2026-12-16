package ricky.ceu.gtvoidtech.integration.theoneprobe;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

import mcjty.theoneprobe.api.ElementAlignment;
import mcjty.theoneprobe.api.IProbeHitData;
import mcjty.theoneprobe.api.IProbeInfo;
import mcjty.theoneprobe.api.IProbeInfoProvider;
import mcjty.theoneprobe.api.ProbeMode;
import mcjty.theoneprobe.api.TextStyleClass;

import ricky.ceu.gtvoidtech.api.capability.IQubitContainer;
import ricky.ceu.gtvoidtech.api.capability.VTCapabilities;

public class QubitContainerInfoProvider implements IProbeInfoProvider {

    @Override
    public String getID() {
        return "gtvoidtech:qubit_container_provider";
    }

    @Override
    public void addProbeInfo(ProbeMode mode, IProbeInfo probeInfo, EntityPlayer player, World world,
                             IBlockState blockState, IProbeHitData data) {
        TileEntity te = world.getTileEntity(data.getPos());
        if (te == null) return;

        // Проверяем сначала грань наведения, а если там нет — любую сторону (чтобы работало с любого ракурса)
        IQubitContainer container = te.getCapability(VTCapabilities.CAPABILITY_QUBIT, data.getSideHit());
        if (container == null) {
            for (EnumFacing side : EnumFacing.VALUES) {
                if (te.hasCapability(VTCapabilities.CAPABILITY_QUBIT, side)) {
                    container = te.getCapability(VTCapabilities.CAPABILITY_QUBIT, side);
                    break;
                }
            }
        }

        if (container != null) {
            long stored = container.getQubitStored();
            long capacity = container.getQubitCapacity();
            long rate = container.getQubitPerTick();

            // Красивая полоска прогресса в стиле GTCEu (бирюзовая для Output, фиолетовая для Input)
            int fillColor = container.isOutput() ? 0xFF00D8FF : 0xFFAA44FF;
            int borderColor = container.isOutput() ? 0xFF007799 : 0xFF662299;

            IProbeInfo horizontalPane = probeInfo.horizontal(probeInfo.defaultLayoutStyle().alignment(ElementAlignment.ALIGN_CENTER));
            horizontalPane.progress(stored, capacity, probeInfo.defaultProgressStyle()
                    .suffix(" / " + capacity + " Qubit")
                    .filledColor(fillColor)
                    .alternateFilledColor(fillColor)
                    .borderColor(borderColor)
                    .numberFormat(mcjty.theoneprobe.api.NumberFormat.COMMAS));

            String directionKey = container.isOutput()
                    ? "gtvoidtech.top.qubit.max_output"
                    : "gtvoidtech.top.qubit.max_input";
            probeInfo.text(TextStyleClass.INFO + "{*" + directionKey + "*} " + TextStyleClass.OK + rate + " Qubit/t");
        }
    }
}
