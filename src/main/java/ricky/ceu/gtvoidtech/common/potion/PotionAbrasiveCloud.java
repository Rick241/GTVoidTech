package ricky.ceu.gtvoidtech.common.potion;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import ricky.ceu.gtvoidtech.common.item.armor.ItemHazmatArmor;

import java.util.Collections;
import java.util.List;

public class PotionAbrasiveCloud extends Potion {

    public static final DamageSource ABRASIVE_DAMAGE = new DamageSource("abrasive_cloud").setDamageBypassesArmor();

    // Путь к вашей текстуре 18x18
    private static final ResourceLocation ICON_TEXTURE = new ResourceLocation("gtvoidtech", "textures/gui/abrasive_cloud.png");

    public PotionAbrasiveCloud() {
        super(true, 0x2B1B3D);
        setPotionName("effect.gtvoidtech.abrasive_cloud");
        setRegistryName("gtvoidtech", "abrasive_cloud");
    }

    @Override
    public List<ItemStack> getCurativeItems() {
        return Collections.emptyList();
    }

    // Отключаем стандартную ванильную сетку иконок
    @Override
    public boolean hasStatusIcon() {
        return false;
    }

    // Отрисовка иконки в окне инвентаря (слева от сетки)
    @SideOnly(Side.CLIENT)
    @Override
    public void renderInventoryEffect(int x, int y, PotionEffect effect, Minecraft mc) {
        if (mc.currentScreen != null) {
            mc.getTextureManager().bindTexture(ICON_TEXTURE);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            Gui.drawModalRectWithCustomSizedTexture(x + 6, y + 7, 0, 0, 18, 18, 18, 18);
        }
    }

    // Отрисовка иконки в правом верхнем углу экрана (HUD)
    @SideOnly(Side.CLIENT)
    @Override
    public void renderHUDEffect(int x, int y, PotionEffect effect, Minecraft mc, float alpha) {
        mc.getTextureManager().bindTexture(ICON_TEXTURE);
        GlStateManager.color(1.0F, 1.0F, 1.0F, alpha);
        Gui.drawModalRectWithCustomSizedTexture(x + 3, y + 3, 0, 0, 18, 18, 18, 18);
    }

    @Override
    public void performEffect(EntityLivingBase entity, int amplifier) {
        if (!entity.world.isRemote) {
            if (entity instanceof EntityPlayer) {
                EntityPlayer player = (EntityPlayer) entity;
                if (ItemHazmatArmor.isWearingFullHazmat(player)) {
                    ItemHazmatArmor.damageHazmatSuit(player, 1);
                    return;
                }
            }

            entity.attackEntityFrom(ABRASIVE_DAMAGE, 2.0F + amplifier);

            if (entity.world instanceof WorldServer) {
                ((WorldServer) entity.world).spawnParticle(
                        EnumParticleTypes.SUSPENDED_DEPTH,
                        entity.posX, entity.posY + entity.height * 0.5, entity.posZ,
                        15, 0.3, 0.5, 0.3, 0.0
                );
            }
        }
    }

    @Override
    public boolean isReady(int duration, int amplifier) {
        return duration % 20 == 0;
    }
}
