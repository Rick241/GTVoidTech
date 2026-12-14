package ricky.ceu.gtvoidtech.client.sound;

import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import ricky.ceu.gtvoidtech.common.VTSounds;
import ricky.ceu.gtvoidtech.common.tileentity.TileEntityBlackHole;

@SideOnly(Side.CLIENT)
public class BlackHoleSound extends MovingSound {

    private final TileEntityBlackHole blackHole;

    public BlackHoleSound(TileEntityBlackHole blackHole) {
        super(VTSounds.BLACK_HOLE_HUM, SoundCategory.BLOCKS);
        this.blackHole = blackHole;
        this.repeat = true;
        this.repeatDelay = 0;
        this.xPosF = blackHole.getPos().getX() + 0.5F;
        this.yPosF = blackHole.getPos().getY() + 0.5F;
        this.zPosF = blackHole.getPos().getZ() + 0.5F;
        this.volume = 0.01F;
        this.pitch = 0.85F;
    }

    @Override
    public void update() {
        if (blackHole.isInvalid() || blackHole.getWorld() == null ||
                !blackHole.getWorld().isBlockLoaded(blackHole.getPos())) {
            this.donePlaying = true;
            return;
        }

        // Пока чёрная дыра не сформирована (масса < 100%) — звук приглушён
        if (!blackHole.isHoleFormed()) {
            this.volume = 0.001F;
            return;
        }

        // Привязываем громкость и глубину тона напрямую к массе чёрной дыры (%)
        float mass = blackHole.getMassPercent();
        float massRatio = Math.max(0.0F, (mass - 100.0F) / 400.0F); // 0.0 при 100%, 1.0 при 500%

        this.volume = Math.min(4.5F, 1.0F + massRatio * 3.5F);
        this.pitch = Math.min(1.25F, 0.78F + massRatio * 0.35F);
    }
}
