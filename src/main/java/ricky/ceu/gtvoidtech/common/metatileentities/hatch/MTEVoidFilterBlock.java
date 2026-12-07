package ricky.ceu.gtvoidtech.common.metatileentities.hatch;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.items.ItemStackHandler;

import org.jetbrains.annotations.NotNull;

import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.ModularUI;
import gregtech.api.gui.widgets.SlotWidget;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockAbilityPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.common.metatileentities.multi.multiblockpart.MetaTileEntityMultiblockPart;

import ricky.ceu.gtvoidtech.api.render.VTTextures;

public class MTEVoidFilterBlock extends MetaTileEntityMultiblockPart
                                implements IMultiblockAbilityPart<MTEVoidFilterBlock> {

    public static final MultiblockAbility<MTEVoidFilterBlock> VOID_FILTER_ABILITY = new MultiblockAbility<>(
            "void_filter_block");

    private final ItemStackHandler filterInventory = new ItemStackHandler(1) {

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return isFilterItem(stack);
        }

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

    /**
     * Проверяет, подходит ли предмет на роль фильтра (можно уточнить под ваши предметы фильтров из VTMetaItems)
     */
    public static boolean isFilterItem(ItemStack stack) {
        if (stack.isEmpty() || ricky.ceu.gtvoidtech.common.item.VTMetaItems.VOID_POLLEN_FILTER == null) {
            return false;
        }
        return ricky.ceu.gtvoidtech.common.item.VTMetaItems.VOID_POLLEN_FILTER.isItemEqual(stack);
    }

    public boolean hasValidFilter() {
        ItemStack stack = filterInventory.getStackInSlot(0);
        if (stack.isEmpty() || !isFilterItem(stack)) return false;
        int damage = stack.hasTagCompound() && stack.getTagCompound() != null ?
                stack.getTagCompound().getInteger("Damage") : 0;
        return damage < 64;
    }

    public void damageFilter(int amount) {
        ItemStack stack = filterInventory.getStackInSlot(0);
        if (stack.isEmpty() || !isFilterItem(stack)) return;

        net.minecraft.nbt.NBTTagCompound tag = stack.hasTagCompound() && stack.getTagCompound() != null ?
                stack.getTagCompound() : new net.minecraft.nbt.NBTTagCompound();
        int newDamage = tag.getInteger("Damage") + amount;

        if (newDamage >= 64) {
            filterInventory.setStackInSlot(0, ItemStack.EMPTY);
        } else {
            tag.setInteger("Damage", newDamage);
            stack.setTagCompound(tag);
        }
        markDirty();
    }

    @Override
    protected ModularUI createUI(EntityPlayer entityPlayer) {
        ModularUI.Builder builder = ModularUI.builder(GuiTextures.BACKGROUND, 176, 166)
                .label(10, 5, getMetaFullName());

        // Ровно 1 слот по центру (x = 79, y = 34)
        builder.widget(new SlotWidget(filterInventory, 0, 79, 34)
                .setBackgroundTexture(GuiTextures.SLOT));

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

    @Override
    public ICubeRenderer getBaseTexture() {
        return VTTextures.VOID_FILTER_CASING;
    }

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
