package ricky.ceu.gtvoidtech.common.metatileentities.hatch;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.items.ItemStackHandler;

import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.ModularUI;
import gregtech.api.gui.widgets.SlotWidget;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockAbilityPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;
import gregtech.common.metatileentities.multi.multiblockpart.MetaTileEntityMultiblockPart;
import ricky.ceu.gtvoidtech.api.render.VTTextures;

public class MTEVoidFilterBlock extends MetaTileEntityMultiblockPart
                                implements IMultiblockAbilityPart<MTEVoidFilterBlock> {

    public static final MultiblockAbility<MTEVoidFilterBlock> VOID_FILTER_ABILITY = new MultiblockAbility<>(
            "void_filter_block");

    private final ItemStackHandler filterInventory = new ItemStackHandler(6) {

        @Override
        protected void onContentsChanged(int slot) {
            markDirty();
        }
    };

    public MTEVoidFilterBlock(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId, 8);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new MTEVoidFilterBlock(metaTileEntityId);
    }

    public boolean hasValidFilter() {
        for (int i = 0; i < filterInventory.getSlots(); i++) {
            ItemStack stack = filterInventory.getStackInSlot(i);
            if (!stack.isEmpty() && (!stack.isItemStackDamageable() || stack.getItemDamage() < stack.getMaxDamage())) {
                return true;
            }
        }
        return false;
    }

    public void damageFilter(int amount) {
        for (int i = 0; i < filterInventory.getSlots(); i++) {
            ItemStack stack = filterInventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                if (stack.isItemStackDamageable()) {
                    stack.setItemDamage(stack.getItemDamage() + amount);
                    if (stack.getItemDamage() >= stack.getMaxDamage()) {
                        filterInventory.setStackInSlot(i, ItemStack.EMPTY);
                    }
                } else {
                    stack.shrink(1);
                }
                markDirty();
                return;
            }
        }
    }

    @Override
    protected ModularUI createUI(EntityPlayer entityPlayer) {
        ModularUI.Builder builder = ModularUI.builder(GuiTextures.BACKGROUND, 176, 166)
                .label(10, 5, getMetaFullName());

        int slotIndex = 0;
        for (int row = 0; row != 2; row++) {
            for (int col = 0; col != 3; col++) {
                builder.widget(new SlotWidget(filterInventory, slotIndex++, 61 + col * 18, 26 + row * 18)
                        .setBackgroundTexture(GuiTextures.SLOT));
            }
        }

        builder.bindPlayerInventory(entityPlayer.inventory, GuiTextures.SLOT, 7, 83);
        return builder.build(getHolder(), entityPlayer);
    }

    @Override
    public MultiblockAbility<MTEVoidFilterBlock> getAbility() {
        return VOID_FILTER_ABILITY;
    }

    @Override
    public void registerAbilities(List<MTEVoidFilterBlock> abilityList) {
        abilityList.add(this);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public ICubeRenderer getBaseTexture() {
        return VTTextures.VOID_FILTER_CASING;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void renderMetaTileEntity(codechicken.lib.render.CCRenderState renderState,
                                     codechicken.lib.vec.Matrix4 translation,
                                     codechicken.lib.render.pipeline.IVertexOperation[] pipeline) {
        super.renderMetaTileEntity(renderState, translation, pipeline);
        gregtech.client.renderer.texture.Textures.COMPRESSOR_OVERLAY.renderOrientedState(
                renderState, translation, pipeline, getFrontFacing(), isActive(), true);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);
        data.setTag("FilterInv", filterInventory.serializeNBT());
        return data;
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        if (data.hasKey("FilterInv")) {
            filterInventory.deserializeNBT(data.getCompoundTag("FilterInv"));
        }
    }
}
