package ricky.ceu.gtvoidtech.common.metatileentities.machines;

import java.util.List;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.pattern.PatternMatchContext;
import gregtech.api.recipes.recipeproperties.IRecipePropertyStorage;
import gregtech.api.unification.material.Materials;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.cube.OrientedOverlayRenderer;
import gregtech.common.blocks.BlockBoilerCasing;
import gregtech.common.blocks.BlockMultiblockCasing;
import gregtech.common.blocks.BlockTurbineCasing;
import gregtech.common.blocks.MetaBlocks;

import gregicality.multiblocks.api.capability.impl.GCYMMultiblockRecipeLogic;

import ricky.ceu.gtvoidtech.api.metatileentity.VTMultiblockController;
import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.api.render.VTTextures;
import ricky.ceu.gtvoidtech.api.util.GTVoidTechTraceabilityPredicate;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;
import ricky.ceu.gtvoidtech.common.metatileentities.hatch.MTEVoidRiftScanner;

public class VTBedrockCrusher extends VTMultiblockController {

    private static final int MAX_DEPTH = 5;

    private int motorTier = 0;
    private int destroyedCount = 0;
    private boolean wasAtMax = false;
    private int completionTicks = 0;

    private BlockPos nextBlockPos = null;
    private BlockPos scannerPos = null;
    private int bedrockLayers = 0;
    private boolean voidBreachOpen = false;


    public VTBedrockCrusher(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId, VTRecipeMaps.BEDROCK_CRUSHER_RECIPES);
        this.recipeMapWorkable = new GCYMMultiblockRecipeLogic(this) {

            @Override
            protected void modifyOverclockPre(@NotNull int[] values, @NotNull IRecipePropertyStorage storage) {
                super.modifyOverclockPre(values, storage);
                if (motorTier > 0) {
                    double speedMultiplier = Math.pow(0.90, motorTier);
                    double energyMultiplier = Math.pow(1.05, motorTier);

                    values[1] = Math.max(1, (int) Math.round(values[1] * speedMultiplier));
                    values[0] = Math.max(1, (int) Math.round(values[0] * energyMultiplier));
                }
            }
        };
    }

    @Override
    protected void formStructure(PatternMatchContext context) {
        super.formStructure(context);
        this.motorTier = context.getOrDefault(GTVoidTechTraceabilityPredicate.MOTOR_TIER_KEY, 0);
        refreshFromScanner();
    }

    @Override
    public void invalidateStructure() {
        super.invalidateStructure();
        this.motorTier = 0;
        this.nextBlockPos = null;
        this.bedrockLayers = 0;
        this.voidBreachOpen = false;
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new VTBedrockCrusher(metaTileEntityId);
    }

    @Nullable
    private MTEVoidRiftScanner getScanner() {
        List<MTEVoidRiftScanner> scanners = getAbilities(MTEVoidRiftScanner.VOID_RIFT_SCANNER_ABILITY);
        return scanners.isEmpty() ? null : scanners.get(0);
    }

    private void refreshFromScanner() {
        MTEVoidRiftScanner scanner = getScanner();
        if (scanner == null) {
            this.nextBlockPos = null;
            this.scannerPos = null;
            this.bedrockLayers = 0;
            this.voidBreachOpen = false;
            return;
        }

        scanner.scanBelow();
        this.scannerPos = scanner.getPos();
        this.bedrockLayers = scanner.getBedrockLayersBelow();
        this.voidBreachOpen = scanner.hasVoidBreach();
        this.nextBlockPos = (destroyedCount < MAX_DEPTH) ? scanner.getTopBedrockPos() : null;
        syncScanStatus();
    }

    @Override
    public void update() {
        super.update();
        if (getWorld() == null || getWorld().isRemote || !isStructureFormed()) return;

        if (getOffsetTimer() % 20 == 0) {
            refreshFromScanner();
        }

        // Останавливаем машину, если бедрок закончился или сканер уже зафиксировал открытую дыру в Пустоту
        if (bedrockLayers == 0 || voidBreachOpen || destroyedCount >= MAX_DEPTH) {
            boolean changed = false;
            if (destroyedCount != 0 && (bedrockLayers == 0 || voidBreachOpen)) {
                destroyedCount = 0;
                changed = true;
            }
            if (this.recipeMapWorkable.isWorkingEnabled() || this.recipeMapWorkable.isActive()) {
                this.recipeMapWorkable.setWorkingEnabled(false);
                this.recipeMapWorkable.invalidate();
                changed = true;
            }
            if (changed) syncScanStatus();
        }

        GCYMMultiblockRecipeLogic logic = (GCYMMultiblockRecipeLogic) this.recipeMapWorkable;
        int currentProgress = logic.getProgress();
        int maxProgress = logic.getMaxProgress();

        if (maxProgress > 0) {
            if (currentProgress >= maxProgress && !wasAtMax) {
                wasAtMax = true;
                completionTicks = 0;
            }
            if (wasAtMax) {
                completionTicks++;
                if (completionTicks >= 2) {
                    destroyNextBlock();
                    wasAtMax = false;
                    completionTicks = 0;
                }
            }
        } else {
            wasAtMax = false;
            completionTicks = 0;
        }
    }

    private void destroyNextBlock() {
        World world = getWorld();
        if (world == null || world.isRemote || nextBlockPos == null) return;

        if (world.getBlockState(nextBlockPos).getBlock() == Blocks.BEDROCK) {
            world.setBlockState(nextBlockPos, Blocks.AIR.getDefaultState(), 3);
            destroyedCount++;
        }

        refreshFromScanner();
    }

    @Override
    protected void addDisplayText(List<ITextComponent> textList) {
        super.addDisplayText(textList);
        if (!isStructureFormed()) return;

        if (nextBlockPos != null) {
            textList.add(new TextComponentString(
                    TextFormatting.GREEN + I18n.format("gtvoidtech.gui.bedrock.found") + TextFormatting.WHITE + " " +
                            nextBlockPos.getX() + ", " + nextBlockPos.getY() + ", " + nextBlockPos.getZ()));
        } else {
            String coords = scannerPos != null ?
                    (scannerPos.getX() + ", " + scannerPos.getY() + ", " + scannerPos.getZ()) : "?";
            textList.add(new TextComponentString(
                    TextFormatting.RED + I18n.format("gtvoidtech.gui.bedrock.not_found") + TextFormatting.GRAY + " (" +
                            coords + ")"));
        }
        textList.add(new TextComponentString(
                TextFormatting.GRAY + I18n.format("gtvoidtech.gui.bedrock.layers") + ": " + TextFormatting.AQUA +
                        bedrockLayers));
        textList.add(new TextComponentString(
                TextFormatting.GRAY + I18n.format("gtvoidtech.gui.bedrock.destroyed") + ": " + destroyedCount + "/" +
                        MAX_DEPTH));
        if (!recipeMapWorkable.isActive() && recipeMapWorkable.isWorkingEnabled()) {
            textList.add(new TextComponentString(
                    TextFormatting.YELLOW + I18n.format("gtvoidtech.gui.bedrock.need_fluid")));
        }
    }

    private void syncScanStatus() {
        if (getWorld() == null || getWorld().isRemote || getOffsetTimer() <= 0) return;
        writeCustomData(101, buf -> {
            buf.writeBoolean(nextBlockPos != null);
            if (nextBlockPos != null) {
                buf.writeBlockPos(nextBlockPos);
            }
            buf.writeBoolean(scannerPos != null);
            if (scannerPos != null) {
                buf.writeBlockPos(scannerPos);
            }
            buf.writeByte(destroyedCount);
            buf.writeByte(bedrockLayers);
            buf.writeBoolean(voidBreachOpen);
        });
    }

    @Override
    public void receiveCustomData(int dataId, PacketBuffer buf) {
        super.receiveCustomData(dataId, buf);
        if (dataId == 101) {
            boolean found = buf.readBoolean();
            nextBlockPos = found ? buf.readBlockPos() : null;
            boolean hasScanner = buf.readBoolean();
            scannerPos = hasScanner ? buf.readBlockPos() : null;
            destroyedCount = buf.readByte();
            bedrockLayers = buf.readByte();
            voidBreachOpen = buf.readBoolean();
        }
    }

    @Override
    protected @NotNull BlockPattern createStructurePattern() {
        return FactoryBlockPattern.start()
                .aisle("     ", "F   F", "KOEIC", "FVVVF", "FCCCF", "FCCCF", "FCCCF", "FCCCF", "FVVVF", "CCCCC")
                .aisle("  Q  ", "  C  ", "CCCCC", "VACAV", "CACAC", "CACAC", "CCCCC", "CPPPC", "VAAAV", "CCCCC")
                .aisle(" Q Q ", " C C ", "CCRCC", "VCGCV", "CCGCC", "CCGCC", "CCGCC", "CPGPC", "VAGAV", "CCCCC")
                .aisle("  Q  ", "  C  ", "CCCCC", "VACAV", "CACAC", "CACAC", "CCCCC", "CPPPC", "VAAAV", "CCCCC")
                .aisle("     ", "F   F", "CCSNC", "FVVVF", "FCCCF", "FCCCF", "FCCCF", "FCCCF", "FVVVF", "CCCCC")
                .where('S', selfPredicate())
                .where('C', states(getCasingState()))
                .where('F', frames(Materials.Steel))
                .where('V', states(getCasingState4()))
                .where('G', states(getCasingState5()))
                .where('P', states(getPipeCasingState()))
                .where('A', air())
                .where('Q', blocks(Blocks.BEDROCK, Blocks.BEDROCK))
                .where(' ', any())
                .where('O', abilities(MultiblockAbility.EXPORT_ITEMS))
                .where('I', abilities(MultiblockAbility.IMPORT_FLUIDS))
                .where('E', abilities(MultiblockAbility.INPUT_ENERGY))
                .where('K', abilities(MultiblockAbility.MAINTENANCE_HATCH))
                .where('N', GTVoidTechTraceabilityPredicate.motorCasings())
                .where('R', abilities(MTEVoidRiftScanner.VOID_RIFT_SCANNER_ABILITY).setExactLimit(1))
                .build();
    }

    @Override
    public boolean isParallel() {
        return false;
    }

    @Override
    public boolean isTiered() {
        return true;
    }

    private static IBlockState getCasingState() {
        return VTMetaBlocks.LARGE_MULTIBLOCK_CASING
                .getState(VTBlockLargeMultiblockCasing.CasingType.BEDROCK_CRUSHER_CASING);
    }

    private IBlockState getPipeCasingState() {
        return MetaBlocks.BOILER_CASING.getState(BlockBoilerCasing.BoilerCasingType.STEEL_PIPE);
    }

    private static IBlockState getCasingState4() {
        return MetaBlocks.MULTIBLOCK_CASING.getState(BlockMultiblockCasing.MultiblockCasingType.GRATE_CASING);
    }

    private static IBlockState getCasingState5() {
        return MetaBlocks.TURBINE_CASING.getState(BlockTurbineCasing.TurbineCasingType.STEEL_GEARBOX);
    }

    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart iMultiblockPart) {
        return VTTextures.BEDROCK_CRUSHER_CASING;
    }

    @Override
    protected @NotNull OrientedOverlayRenderer getFrontOverlay() {
        return VTTextures.BEDROCK_CRUSHER_OVERLAY;
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World player, List tooltip, boolean advanced) {
        super.addInformation(stack, player, tooltip, advanced);
        tooltip.add(I18n.format("gtvoidtech.machine.bedrock_crusher.description1"));
        tooltip.add(I18n.format("gtvoidtech.machine.bedrock_crusher.description2"));
        tooltip.add(I18n.format("gtvoidtech.machine.bedrock_crusher.description3"));
    }
}
