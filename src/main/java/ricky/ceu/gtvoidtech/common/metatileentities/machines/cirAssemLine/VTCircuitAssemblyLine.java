package ricky.ceu.gtvoidtech.common.metatileentities.machines.cirAssemLine;

import java.util.List;

import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.items.ItemStackHandler;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.ModularUI;
import gregtech.api.gui.widgets.SlotWidget;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.metatileentity.multiblock.RecipeMapMultiblockController;
import gregtech.api.pattern.BlockPattern;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;

import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.api.util.CircuitImprintHelper;
import ricky.ceu.gtvoidtech.common.item.VTMetaItems;

public class VTCircuitAssemblyLine extends RecipeMapMultiblockController {

    private final ItemStackHandler imprintSlot = new ItemStackHandler(1) {

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return VTMetaItems.CIRCUIT_IMPRINT.isItemEqual(stack) &&
                    !CircuitImprintHelper.getImprintedCircuit(stack).isEmpty();
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            super.onContentsChanged(slot);
            markDirty();
        }
    };

    public VTCircuitAssemblyLine(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId, VTRecipeMaps.CIRCUIT_ASSEMBLY_LINE_RECIPES);
        this.recipeMapWorkable = new CircuitAssemblyLineLogic(this);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new VTCircuitAssemblyLine(metaTileEntityId);
    }

    public @NotNull ItemStack getImprintStack() {
        return imprintSlot.getStackInSlot(0);
    }

    @Override
    protected @NotNull BlockPattern createStructurePattern() {
        return CircuitAssemblyLineStructure.create(this, selfPredicate());
    }

    @SideOnly(Side.CLIENT)
    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart sourcePart) {
        return Textures.SOLID_STEEL_CASING;
    }

    @SideOnly(Side.CLIENT)
    @Override
    protected @NotNull ICubeRenderer getFrontOverlay() {
        return Textures.ASSEMBLER_OVERLAY;
    }

    @Override
    protected ModularUI.Builder createUITemplate(EntityPlayer entityPlayer) {
        ModularUI.Builder builder = super.createUITemplate(entityPlayer);
        builder.widget(new SlotWidget(imprintSlot, 0, 152, 104, true, true)
                .setBackgroundTexture(GuiTextures.SLOT, GuiTextures.CIRCUIT_OVERLAY)
                .setTooltipText("gtvoidtech.machine.circuit_assembly_line.imprint_slot"));
        return builder;
    }

    @Override
    protected void addDisplayText(List<ITextComponent> textList) {
        super.addDisplayText(textList);
        if (isStructureFormed()) {
            ItemStack imprinted = CircuitImprintHelper.getImprintedCircuit(getImprintStack());
            if (!imprinted.isEmpty()) {
                textList.add(new TextComponentTranslation("gtvoidtech.machine.circuit_assembly_line.target",
                        imprinted.getDisplayName())
                                .setStyle(new Style().setColor(TextFormatting.AQUA)));
            } else {
                textList.add(new TextComponentTranslation("gtvoidtech.machine.circuit_assembly_line.no_imprint")
                        .setStyle(new Style().setColor(TextFormatting.RED)));
            }
        }
    }

    @Override
    public void onRemoval() {
        super.onRemoval();
        if (!getWorld().isRemote) {
            ItemStack stack = imprintSlot.getStackInSlot(0);
            if (!stack.isEmpty()) {
                InventoryHelper.spawnItemStack(getWorld(),
                        getPos().getX(), getPos().getY(), getPos().getZ(), stack);
            }
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);
        data.setTag("ImprintSlot", imprintSlot.serializeNBT());
        return data;
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        if (data.hasKey("ImprintSlot")) {
            imprintSlot.deserializeNBT(data.getCompoundTag("ImprintSlot"));
        }
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, @NotNull List<String> tooltip,
                               boolean advanced) {
        super.addInformation(stack, world, tooltip, advanced);
        tooltip.add(I18n.format("gtvoidtech.machine.circuit_assembly_line.tooltip.1"));
        tooltip.add(I18n.format("gtvoidtech.machine.circuit_assembly_line.tooltip.2"));
    }
}
