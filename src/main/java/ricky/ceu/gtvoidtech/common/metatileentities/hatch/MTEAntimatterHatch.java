package ricky.ceu.gtvoidtech.common.metatileentities.hatch;

import java.util.List;

import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemStackHandler;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.GTValues;
import gregtech.api.capability.GregtechCapabilities;
import gregtech.api.capability.IElectricItem;
import gregtech.api.capability.IEnergyContainer;
import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.ModularUI;
import gregtech.api.gui.widgets.SlotWidget;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockAbilityPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.metatileentity.multiblock.MultiblockControllerBase;
import gregtech.client.renderer.texture.Textures;
import gregtech.common.metatileentities.multi.multiblockpart.MetaTileEntityMultiblockPart;

import codechicken.lib.render.CCRenderState;
import codechicken.lib.render.pipeline.IVertexOperation;
import codechicken.lib.vec.Matrix4;
import ricky.ceu.gtvoidtech.common.item.VTMetaItems;
import ricky.ceu.gtvoidtech.common.item.behaviors.AntimatterCellBehavior;

public class MTEAntimatterHatch extends MetaTileEntityMultiblockPart
                                implements IMultiblockAbilityPart<MTEAntimatterHatch> {

    public static final MultiblockAbility<MTEAntimatterHatch> ANTIMATTER_HATCH_ABILITY = new MultiblockAbility<>(
            "antimatter_cell_hatch");

    private ItemStackHandler cellInventory;

    public MTEAntimatterHatch(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId, GTValues.UHV);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new MTEAntimatterHatch(metaTileEntityId);
    }

    @Override
    protected IItemHandlerModifiable createImportItemHandler() {
        if (this.cellInventory == null) {
            this.cellInventory = new ItemStackHandler(1) {

                @Override
                public boolean isItemValid(int slot, @NotNull ItemStack stack) {
                    return VTMetaItems.ANTIMATTER_CONTAINMENT_CELL.isItemEqual(stack);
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
        }
        return this.cellInventory;
    }

    public @NotNull ItemStack getCellStack() {
        return importItems.getStackInSlot(0);
    }

    public boolean hasChargedAntimatterCell() {
        ItemStack stack = getCellStack();
        if (stack.isEmpty() || !VTMetaItems.ANTIMATTER_CONTAINMENT_CELL.isItemEqual(stack)) return false;
        return AntimatterCellBehavior.getAntimatterAmount(stack) > 0 && AntimatterCellBehavior.isSafelyCharged(stack);
    }

    public boolean consumeAntimatter(int amountMb) {
        ItemStack stack = getCellStack();
        if (!hasChargedAntimatterCell()) return false;
        int current = AntimatterCellBehavior.getAntimatterAmount(stack);
        if (current < amountMb) return false;
        AntimatterCellBehavior.setAntimatterAmount(stack, current - amountMb);
        markDirty();
        return true;
    }

    /**
     * Подпитывает магнитную ловушку капсулы от сети реактора или разряжает её при потере питания.
     */
    public void tickCellContainment(@Nullable IEnergyContainer reactorEnergy) {
        if (getWorld() == null || getWorld().isRemote) return;
        ItemStack stack = getCellStack();
        if (stack.isEmpty()) return;

        int antimatter = AntimatterCellBehavior.getAntimatterAmount(stack);
        IElectricItem electric = stack.getCapability(GregtechCapabilities.CAPABILITY_ELECTRIC_ITEM, null);
        if (electric == null) return;

        // 1. Зарядка капсулы до максимума, если у реактора есть энергия
        if (reactorEnergy != null && reactorEnergy.getEnergyStored() > 0 &&
                electric.getCharge() < electric.getMaxCharge()) {
            long needed = Math.min(electric.getMaxCharge() - electric.getCharge(), GTValues.V[GTValues.UHV]);
            long drawn = Math.min(needed, reactorEnergy.getEnergyStored());
            if (drawn > 0) {
                reactorEnergy.removeEnergy(drawn);
                electric.charge(drawn, GTValues.UHV, true, false);
                markDirty();
            }
        }

        // 2. Если внутри есть антиматерия — поддерживаем поле удержания
        if (antimatter > 0) {
            long discharged = electric.discharge(AntimatterCellBehavior.DRAIN_PER_TICK, GTValues.UHV, true, false,
                    false);
            if (discharged < AntimatterCellBehavior.DRAIN_PER_TICK) {
                // Авария: капсула разрядилась прямо в порту!
                cellInventory.setStackInSlot(0, ItemStack.EMPTY);
                markDirty();
                float power = 6.0F + (antimatter / 1000.0F) * 20.0F;
                getWorld().createExplosion(null, getPos().getX() + 0.5, getPos().getY() + 0.5, getPos().getZ() + 0.5,
                        power, true);
            }
        }
    }

    @Override
    public void update() {
        super.update();
        if (getWorld() != null && !getWorld().isRemote) {
            // Если люк не подключён к сформированному контроллеру, капсула всё равно тратит заряд
            MultiblockControllerBase controller = getController();
            if (controller == null || !controller.isStructureFormed()) {
                tickCellContainment(null);
            }
        }
    }

    @Override
    public MultiblockAbility<MTEAntimatterHatch> getAbility() {
        return ANTIMATTER_HATCH_ABILITY;
    }

    @Override
    public void registerAbilities(List<MTEAntimatterHatch> abilityList) {
        abilityList.add(this);
    }

    @Override
    protected ModularUI createUI(EntityPlayer entityPlayer) {
        return ModularUI.builder(GuiTextures.BACKGROUND, 176, 166)
                .label(6, 6, getMetaFullName())
                .widget(new SlotWidget(cellInventory, 0, 79, 34, true, true)
                        .setBackgroundTexture(GuiTextures.SLOT, GuiTextures.BATTERY_OVERLAY))
                .bindPlayerInventory(entityPlayer.inventory, GuiTextures.SLOT, 7, 83)
                .build(getHolder(), entityPlayer);
    }

    @Override
    public void renderMetaTileEntity(CCRenderState renderState, Matrix4 translation, IVertexOperation[] pipeline) {
        super.renderMetaTileEntity(renderState, translation, pipeline);
        if (shouldRenderOverlay()) {
            Textures.ENERGY_IN.renderSided(getFrontFacing(), renderState, translation, pipeline);
        }
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, @NotNull List<String> tooltip,
                               boolean advanced) {
        super.addInformation(stack, world, tooltip, advanced);
        tooltip.add(I18n.format("gtvoidtech.machine.antimatter_hatch.tooltip.1"));
        tooltip.add(I18n.format("gtvoidtech.machine.antimatter_hatch.tooltip.2"));
    }
}
