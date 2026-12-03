package ricky.ceu.gtvoidtech.client.gui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;

import ricky.ceu.gtvoidtech.common.container.ContainerPatternTerminal;
import ricky.ceu.gtvoidtech.common.parts.PartPatternTerminal;

public class GuiPatternTerminal extends GuiContainer {

    private final PartPatternTerminal terminal;

    public GuiPatternTerminal(InventoryPlayer playerInv, PartPatternTerminal terminal) {
        super(new ContainerPatternTerminal(playerInv, terminal));
        this.terminal = terminal;
        this.xSize = 176;
        this.ySize = 166;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        fontRenderer.drawString("Pattern Terminal", 8, 6, 0x404040);
        var hatches = terminal.findPatternHatches();
        fontRenderer.drawString("Hatches: " + hatches.size(), 8, 20, 0x404040);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        // Можно нарисовать фон
    }
}
