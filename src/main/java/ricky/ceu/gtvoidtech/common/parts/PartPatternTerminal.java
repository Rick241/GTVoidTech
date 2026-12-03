package ricky.ceu.gtvoidtech.common.parts;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;

import appeng.api.parts.IPartModel;
import appeng.core.AppEng;
import appeng.items.parts.PartModels;
import appeng.parts.reporting.AbstractPartTerminal;
import appeng.parts.reporting.PartTerminal;
import ricky.ceu.gtvoidtech.GTVoidTech;
import ricky.ceu.gtvoidtech.common.metatileentities.hatch.MTEPatternHatch;

public class PartPatternTerminal extends AbstractPartTerminal {

    @PartModels
    public static final ResourceLocation MODEL_OFF = new ResourceLocation(AppEng.MOD_ID, "part/terminal_off");
    @PartModels
    public static final ResourceLocation MODEL_ON = new ResourceLocation(AppEng.MOD_ID, "part/terminal_on");

    public PartPatternTerminal(ItemStack is) {
        super(is);
    }

    @Override
    public boolean onPartActivate(EntityPlayer player, EnumHand hand, Vec3d pos) {
        if (!player.world.isRemote) {
            player.openGui(GTVoidTech.instance, 100, player.world,
                    getHost().getTile().getPos().getX(),
                    getHost().getTile().getPos().getY(),
                    getHost().getTile().getPos().getZ());
        }
        return true;
    }

    @Override
    public IPartModel getStaticModels() {
        return PartTerminal.MODELS_OFF;
    }

    public List<MTEPatternHatch> findPatternHatches() {
        List<MTEPatternHatch> list = new ArrayList<>();
        try {
            if (getProxy() == null || !getProxy().isActive()) return list;
            var grid = getProxy().getGrid();
            for (var node : grid.getMachines(appeng.api.networking.IGridHost.class)) {
                if (node != null && node.isActive() && node.getMachine() instanceof MTEPatternHatch hatch) {
                    list.add(hatch);
                }
            }
        } catch (Exception ignored) {}
        return list;
    }
}
