package ricky.ceu.gtvoidtech.common.metatileentities.machines.quantComp;

import java.util.List;

import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.metatileentity.multiblock.RecipeMapMultiblockController;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.PatternMatchContext;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;

import ricky.ceu.gtvoidtech.api.capability.IQubitContainer;
import ricky.ceu.gtvoidtech.api.metatileentity.multiblock.VTMultiblockAbility;
import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.api.render.VTTextures;

public class VTQuantumComputer extends RecipeMapMultiblockController {

    private static final int SYNC_QUBIT_STATS = 201;
    private List<IQubitContainer> qubitOutputs;
    private long currentQubitPerTick;
    private long currentQubitStored;
    private long maxQubitCapacity;

    public VTQuantumComputer(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId, VTRecipeMaps.QUANTUM_COMPUTER_RECIPES);
        this.recipeMapWorkable = new QuantumComputerRecipeLogic(this);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new VTQuantumComputer(metaTileEntityId);
    }

    public List<IQubitContainer> getQubitOutputs() {
        return qubitOutputs;
    }

    public long getCurrentQubitStored() {
        return currentQubitStored;
    }

    public long getMaxQubitCapacity() {
        return maxQubitCapacity;
    }

    public void setCurrentQubitPerTick(long currentQubitPerTick) {
        this.currentQubitPerTick = currentQubitPerTick;
    }

    @Override
    protected void formStructure(PatternMatchContext context) {
        super.formStructure(context);
        this.qubitOutputs = getAbilities(VTMultiblockAbility.OUTPUT_QUBIT);
        updateBufferStats();
    }

    @Override
    public void invalidateStructure() {
        super.invalidateStructure();
        this.qubitOutputs = null;
        this.currentQubitPerTick = 0;
    }

    // ✅ Периодический вызов из контроллера для GUI без открытия
    @Override
    protected void updateFormedValid() {
        super.updateFormedValid();
        if (getWorld() != null && !getWorld().isRemote) {
            // Обновляем статы каждые 10 тиков (0.5 сек) для синхронизации с клиентом
            if (getOffsetTimer() % 10 == 0) {
                updateBufferStats();
            }
        }
    }

    public void updateBufferStats() {
        long stored = 0;
        long cap = 0;
        if (qubitOutputs != null) {
            for (IQubitContainer out : qubitOutputs) {
                stored += out.getQubitStored();
                cap += out.getQubitCapacity();
            }
        }
        syncQubitStats(stored, cap, currentQubitPerTick);
    }

    private void syncQubitStats(long stored, long capacity, long genPerTick) {
        if (this.currentQubitStored != stored || this.maxQubitCapacity != capacity ||
                this.currentQubitPerTick != genPerTick) {
            this.currentQubitStored = stored;
            this.maxQubitCapacity = capacity;
            this.currentQubitPerTick = genPerTick;
            if (getWorld() != null && !getWorld().isRemote) {
                writeCustomData(SYNC_QUBIT_STATS, buf -> {
                    buf.writeLong(this.currentQubitStored);
                    buf.writeLong(this.maxQubitCapacity);
                    buf.writeLong(this.currentQubitPerTick);
                });
            }
        }
    }

    @Override
    public void receiveCustomData(int dataId, PacketBuffer buf) {
        super.receiveCustomData(dataId, buf);
        if (dataId == SYNC_QUBIT_STATS) {
            this.currentQubitStored = buf.readLong();
            this.maxQubitCapacity = buf.readLong();
            this.currentQubitPerTick = buf.readLong();
            scheduleRenderUpdate();
        }
    }

    @Override
    public void writeInitialSyncData(PacketBuffer buf) {
        super.writeInitialSyncData(buf);
        buf.writeLong(this.currentQubitStored);
        buf.writeLong(this.maxQubitCapacity);
        buf.writeLong(this.currentQubitPerTick);
    }

    @Override
    public void receiveInitialSyncData(PacketBuffer buf) {
        super.receiveInitialSyncData(buf);
        this.currentQubitStored = buf.readLong();
        this.maxQubitCapacity = buf.readLong();
        this.currentQubitPerTick = buf.readLong();
    }

    @Override
    protected @NotNull BlockPattern createStructurePattern() {
        return QuantumComputerStructure.create(this, selfPredicate());
    }

    @SideOnly(Side.CLIENT)
    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart sourcePart) {
        return Textures.COMPUTER_CASING;
    }

    @SideOnly(Side.CLIENT)
    @Override
    protected @NotNull ICubeRenderer getFrontOverlay() {
        return VTTextures.QUANTUM_PC_OVERLAY;
    }

    @Override
    protected void addDisplayText(List<ITextComponent> textList) {
        super.addDisplayText(textList);
        if (isStructureFormed()) {
            textList.add(new TextComponentTranslation("gtvoidtech.machine.quantum_computer.buffer",
                    currentQubitStored, maxQubitCapacity)
                            .setStyle(new Style().setColor(TextFormatting.LIGHT_PURPLE)));
            if (isActive() && currentQubitPerTick > 0) {
                textList.add(new TextComponentTranslation("gtvoidtech.machine.quantum_computer.generation",
                        currentQubitPerTick)
                                .setStyle(new Style().setColor(TextFormatting.AQUA)));
            }
        }
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, @NotNull List<String> tooltip,
                               boolean advanced) {
        super.addInformation(stack, world, tooltip, advanced);
        tooltip.add(I18n.format("gtvoidtech.machine.quantum_computer.tooltip.1"));
        tooltip.add(I18n.format("gtvoidtech.machine.quantum_computer.tooltip.2"));
    }
}
