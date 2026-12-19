package ricky.ceu.gtvoidtech.common.metatileentities.machines;

import static gregtech.api.util.RelativeDirection.*;

import java.util.List;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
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

import gregtech.api.capability.impl.MultiblockRecipeLogic;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.metatileentity.multiblock.RecipeMapMultiblockController;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.pattern.PatternMatchContext;
import gregtech.api.recipes.Recipe;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;
import gregtech.common.ConfigHolder;
import gregtech.common.blocks.BlockComputerCasing;
import gregtech.common.blocks.MetaBlocks;

import ricky.ceu.gtvoidtech.api.capability.IQubitContainer;
import ricky.ceu.gtvoidtech.api.metatileentity.multiblock.VTMultiblockAbility;
import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.api.recipes.recipeproperties.QubitGenProperty;
import ricky.ceu.gtvoidtech.api.render.VTTextures;

public class VTQuantumComputer extends RecipeMapMultiblockController {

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

    @Override
    protected void formStructure(PatternMatchContext context) {
        super.formStructure(context);
        this.qubitOutputs = getAbilities(VTMultiblockAbility.OUTPUT_QUBIT);
        updateBuffStats();
    }

    private void updateBuffStats() {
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

    @Override
    public void writeInitialSyncData(net.minecraft.network.PacketBuffer buf) {
        super.writeInitialSyncData(buf);
        buf.writeLong(this.currentQubitStored);
        buf.writeLong(this.maxQubitCapacity);
        buf.writeLong(this.currentQubitPerTick);
    }

    @Override
    public void receiveInitialSyncData(net.minecraft.network.PacketBuffer buf) {
        super.receiveInitialSyncData(buf);
        this.currentQubitStored = buf.readLong();
        this.maxQubitCapacity = buf.readLong();
        this.currentQubitPerTick = buf.readLong();
    }

    @Override
    public void invalidateStructure() {
        super.invalidateStructure();
        this.qubitOutputs = null;
        this.currentQubitPerTick = 0;
    }

    @Override
    protected @NotNull BlockPattern createStructurePattern() {
        // Куб 3x3x3 из Gregicality Legacy с Input Bus для процессоров и Output Qubit Hatch
        return FactoryBlockPattern.start(RIGHT, FRONT, UP)
                .aisle("XSX", "XXX", "XXX")
                .aisle("XXX", "XCX", "XXX")
                .aisle("XXX", "XXX", "XXX")
                .where('S', selfPredicate())
                .where('C', states(getCoreState()))
                .where('X', states(getCasingState()).setMinGlobalLimited(16)
                        .or(autoAbilities(true, true, true, false, false, false, false))
                        .or(abilities(VTMultiblockAbility.OUTPUT_QUBIT).setMinGlobalLimited(1).setMaxGlobalLimited(4)))
                .build();
    }

    protected IBlockState getCasingState() {
        return MetaBlocks.COMPUTER_CASING.getState(BlockComputerCasing.CasingType.COMPUTER_CASING);
    }

    protected IBlockState getCoreState() {
        return MetaBlocks.COMPUTER_CASING.getState(BlockComputerCasing.CasingType.ADVANCED_COMPUTER_CASING);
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

    private class QuantumComputerRecipeLogic extends MultiblockRecipeLogic {

        public QuantumComputerRecipeLogic(RecipeMapMultiblockController tileEntity) {
            super(tileEntity, true);
        }

        @Override
        public boolean checkRecipe(@NotNull Recipe recipe) {
            if (!super.checkRecipe(recipe)) return false;
            // Запускаем рецепт только если в выходных люках кубитов есть свободное место
            return getFreeQubitSpace() > 0;
        }

        public void update() {
            super.update();
            if (!getWorld().isRemote && isStructureFormed()) {
                updateBufferStats();
            }
        }

        @Override
        protected void updateRecipeProgress() {
            updateBufferStats();

            if (canRecipeProgress && drawEnergy(recipeEUt, true)) {
                long freeSpace = maxQubitCapacity - currentQubitStored;
                if (freeSpace <= 0) {
                    currentQubitPerTick = 0;
                    return;
                }

                drawEnergy(recipeEUt, false);

                int targetGen = previousRecipe != null ? previousRecipe.getProperty(QubitGenProperty.getInstance(), 0) :
                        0;
                long totalGen = (long) targetGen * getOverclockMultiplier();

                long remaining = totalGen;
                if (qubitOutputs != null) {
                    for (IQubitContainer out : qubitOutputs) {
                        if (remaining <= 0) break;
                        long toPush = Math.min(remaining, out.getQubitPerTick());
                        remaining -= out.addQubit(toPush);
                    }
                }
                currentQubitPerTick = totalGen - remaining;
                updateBufferStats();

                if (++progressTime > maxProgressTime) {
                    completeRecipe();
                    currentQubitPerTick = 0;
                }
                if (this.hasNotEnoughEnergy) {
                    this.hasNotEnoughEnergy = false;
                }
            } else if (recipeEUt > 0) {
                currentQubitPerTick = 0;
                if (progressTime >= 2) {
                    if (ConfigHolder.machines.recipeProgressLowEnergy) {
                        this.progressTime = 1;
                    } else {
                        this.progressTime = Math.max(1, progressTime - 2);
                    }
                }
                if (!this.hasNotEnoughEnergy) {
                    this.hasNotEnoughEnergy = true;
                }
            }
        }

        private void updateBufferStats() {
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

        private long getFreeQubitSpace() {
            if (qubitOutputs == null || qubitOutputs.isEmpty()) return 0;
            long space = 0;
            for (IQubitContainer out : qubitOutputs) {
                space += (out.getQubitCapacity() - out.getQubitStored());
            }
            return space;
        }

        private int getOverclockMultiplier() {
            if (previousRecipe == null || previousRecipe.getEUt() <= 0) return 1;
            int ratio = (int) (recipeEUt / previousRecipe.getEUt());
            return Math.max(1, ratio);
        }
    }

    private void syncQubitStats(long stored, long capacity, long genPerTick) {
        if (this.currentQubitStored != stored || this.maxQubitCapacity != capacity ||
                this.currentQubitPerTick != genPerTick) {
            this.currentQubitStored = stored;
            this.maxQubitCapacity = capacity;
            this.currentQubitPerTick = genPerTick;
            if (!getWorld().isRemote) {
                writeCustomData(201, buf -> {
                    buf.writeLong(this.currentQubitStored);
                    buf.writeLong(this.maxQubitCapacity);
                    buf.writeLong(this.currentQubitPerTick);
                });
            }
        }
    }

    @Override
    public void receiveCustomData(int dataId, net.minecraft.network.PacketBuffer buf) {
        super.receiveCustomData(dataId, buf);
        if (dataId == 201) {
            this.currentQubitStored = buf.readLong();
            this.maxQubitCapacity = buf.readLong();
            this.currentQubitPerTick = buf.readLong();
        }
    }
}
