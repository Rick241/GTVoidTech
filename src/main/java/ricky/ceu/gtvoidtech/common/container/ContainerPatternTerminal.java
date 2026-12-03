package ricky.ceu.gtvoidtech.common.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import ricky.ceu.gtvoidtech.common.parts.PartPatternTerminal;

public class ContainerPatternTerminal extends Container {

    private final PartPatternTerminal terminal;

    public ContainerPatternTerminal(InventoryPlayer playerInv, PartPatternTerminal terminal) {
        this.terminal = terminal;

        // Слоты игрока
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlotToContainer(new Slot(playerInv, col, 8 + col * 18, 142));
        }
    }

    public PartPatternTerminal getTerminal() {
        return terminal;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return true;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        return ItemStack.EMPTY;
    }
}
