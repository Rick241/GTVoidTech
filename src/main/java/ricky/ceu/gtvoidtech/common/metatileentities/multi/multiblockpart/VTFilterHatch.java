package ricky.ceu.gtvoidtech.common.metatileentities.multi.multiblockpart;

import java.util.List;

import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.items.ItemStackHandler;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.ModularUI;
import gregtech.api.gui.widgets.SlotWidget;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockAbilityPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.client.renderer.texture.Textures;
import gregtech.common.metatileentities.multi.multiblockpart.MetaTileEntityMultiblockPart;

import codechicken.lib.render.CCRenderState;
import codechicken.lib.render.pipeline.IVertexOperation;
import codechicken.lib.vec.Matrix4;
import ricky.ceu.gtvoidtech.api.util.GTVoidTechTraceabilityPredicate;

public class VTFilterHatch extends MetaTileEntityMultiblockPart
                           implements IMultiblockAbilityPart<GTVoidTechTraceabilityPredicate.IFilterHatch>,
                           GTVoidTechTraceabilityPredicate.IFilterHatch {

    private final ItemStackHandler filterSlot = new ItemStackHandler(1) {

        @Override
        protected void onContentsChanged(int slot) {
            markDirty();
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return isValidFilterItem(stack);
        }
    };

    public VTFilterHatch(ResourceLocation metaTileEntityId, int tier) {
        super(metaTileEntityId, tier);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new VTFilterHatch(metaTileEntityId, getTier());
    }

    /**
     * Проверяет, подходит ли предмет как фильтр (принимает кастомные фильтры GTVoidTech или повреждаемые картриджи)
     */
    public static boolean isValidFilterItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        String regName = String.valueOf(stack.getItem().getRegistryName());
        // Принимаем любой предмет со словом "filter" в registryName или unlocalizedName, либо повреждаемый
        // предмет-фильтр
        return regName.contains("filter") || stack.getTranslationKey().toLowerCase().contains("filter");
    }

    @Override
    public boolean hasValidFilter() {
        ItemStack stack = filterSlot.getStackInSlot(0);
        if (!isValidFilterItem(stack)) return false;
        return !stack.isItemStackDamageable() || stack.getItemDamage() < stack.getMaxDamage();
    }

    @Override
    public int getFilterTier() {
        if (!hasValidFilter()) return 0;
        ItemStack stack = filterSlot.getStackInSlot(0);
        String name = stack.getTranslationKey().toLowerCase();
        if (name.contains("uhv") || name.contains("void")) return 4;
        if (name.contains("zpm") || name.contains("luv")) return 3;
        if (name.contains("iv") || name.contains("ev")) return 2;
        return 1;
    }

    @Override
    public double getFilterEfficiency() {
        if (!hasValidFilter()) return 0.0;
        ItemStack stack = filterSlot.getStackInSlot(0);
        int maxDamage = stack.getMaxDamage();
        double condition = (stack.isItemStackDamageable() && maxDamage > 0) ?
                1.0 - ((double) stack.getItemDamage() / maxDamage) : 1.0;

        double tierFactor = Math.min(1.0, 0.4 + getFilterTier() * 0.15);
        return Math.max(0.1, tierFactor * condition);
    }

    @Override
    public void damageFilter(int amount) {
        ItemStack stack = filterSlot.getStackInSlot(0);
        if (stack.isEmpty()) return;
        if (stack.isItemStackDamageable()) {
            int nextDamage = stack.getItemDamage() + amount;
            if (nextDamage >= stack.getMaxDamage()) {
                filterSlot.setStackInSlot(0, ItemStack.EMPTY); // Фильтр полностью износился
            } else {
                stack.setItemDamage(nextDamage);
                markDirty();
            }
        }
    }

    @Override
    public MultiblockAbility<GTVoidTechTraceabilityPredicate.IFilterHatch> getAbility() {
        return GTVoidTechTraceabilityPredicate.FILTER_HATCH_ABILITY;
    }

    @Override
    public void registerAbilities(List<GTVoidTechTraceabilityPredicate.IFilterHatch> abilityList) {
        abilityList.add(this);
    }

    @Override
    public void renderMetaTileEntity(CCRenderState renderState, Matrix4 translation, IVertexOperation[] pipeline) {
        super.renderMetaTileEntity(renderState, translation, pipeline);
        if (shouldRenderOverlay()) {
            Textures.FILTER_OVERLAY.renderSided(getFrontFacing(), renderState, translation, pipeline);
        }
    }

    @Override
    protected ModularUI createUI(EntityPlayer entityPlayer) {
        ModularUI.Builder builder = ModularUI.builder(GuiTextures.BACKGROUND, 176, 166)
                .label(8, 6, getMetaFullName());

        builder.widget(new SlotWidget(filterSlot, 0, 79, 34, true, true)
                .setBackgroundTexture(GuiTextures.SLOT));

        builder.dynamicLabel(8, 58, () -> {
            if (!hasValidFilter()) {
                return I18n.format("gtvoidtech.gui.filter_hatch.empty");
            }
            int eff = (int) Math.round(getFilterEfficiency() * 100);
            return I18n.format("gtvoidtech.gui.filter_hatch.status", getFilterTier(), eff);
        }, 0x404040);

        builder.bindPlayerInventory(entityPlayer.inventory, GuiTextures.SLOT, 8, 84);
        return builder.build(getHolder(), entityPlayer);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);
        data.setTag("FilterSlot", filterSlot.serializeNBT());
        return data;
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        if (data.hasKey("FilterSlot")) {
            filterSlot.deserializeNBT(data.getCompoundTag("FilterSlot"));
        }
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, @NotNull List<String> tooltip,
                               boolean advanced) {
        super.addInformation(stack, world, tooltip, advanced);
        tooltip.add(I18n.format("gtvoidtech.machine.filter_hatch.tooltip"));
    }
}
