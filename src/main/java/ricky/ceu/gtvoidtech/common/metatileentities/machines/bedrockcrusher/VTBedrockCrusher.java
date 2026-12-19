package ricky.ceu.gtvoidtech.common.metatileentities.machines.bedrockcrusher;

import java.util.List;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.PatternMatchContext;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.cube.OrientedOverlayRenderer;

import ricky.ceu.gtvoidtech.api.capability.IVoidRiftScanner;
import ricky.ceu.gtvoidtech.api.metatileentity.VTMultiblockController;
import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.api.render.VTTextures;
import ricky.ceu.gtvoidtech.api.util.GTVoidTechTraceabilityPredicate;
import ricky.ceu.gtvoidtech.common.metatileentities.hatch.MTEVoidRiftScanner;

public class VTBedrockCrusher extends VTMultiblockController {

    private static final int MAX_DEPTH = 5;
    private static final int SCAN_INTERVAL_TICKS = 20;

    private final BedrockCrusherState state = new BedrockCrusherState();
    private final BedrockCrusherState lastSynced = new BedrockCrusherState();

    private int motorTier = 0;

    public VTBedrockCrusher(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId, VTRecipeMaps.BEDROCK_CRUSHER_RECIPES);
        this.recipeMapWorkable = new BedrockCrusherRecipeLogic(this);
    }

    // ---------------- Lifecycle ----------------

    @Override
    protected void formStructure(PatternMatchContext context) {
        super.formStructure(context);
        this.motorTier = context.getOrDefault(GTVoidTechTraceabilityPredicate.MOTOR_TIER_KEY, 0);
        if (recipeMapWorkable instanceof BedrockCrusherRecipeLogic) {
            ((BedrockCrusherRecipeLogic) recipeMapWorkable).setMotorTier(motorTier);
        }
        refreshFromScanner();
    }

    @Override
    public void invalidateStructure() {
        super.invalidateStructure();
        this.motorTier = 0;
        state.setBedrockLayers(0);
        state.setNextBlockPos(null);
        state.setScannerPos(null);
        state.setVoidBreachOpen(false);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new VTBedrockCrusher(metaTileEntityId);
    }

    // ---------------- NBT ----------------

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);
        state.writeToNBT(data);
        return data;
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        state.readFromNBT(data);
    }

    // ---------------- Scanner ----------------

    @Nullable
    private IVoidRiftScanner getScanner() {
        List<MTEVoidRiftScanner> scanners =
                getAbilities(MTEVoidRiftScanner.VOID_RIFT_SCANNER_ABILITY);
        return scanners.isEmpty() ? null : scanners.get(0);
    }

    private void refreshFromScanner() {
        IVoidRiftScanner scanner = getScanner();
        if (scanner == null) {
            state.setNextBlockPos(null);
            state.setScannerPos(null);
            state.setBedrockLayers(0);
            state.setVoidBreachOpen(false);
            syncScanStatus();
            return;
        }

        scanner.scanBelow();
        state.setScannerPos(scanner.getPos());
        state.setBedrockLayers(scanner.getBedrockLayersBelow());
        state.setVoidBreachOpen(scanner.hasVoidBreach());
        state.setNextBlockPos(
                state.getDestroyedCount() < MAX_DEPTH ? scanner.getTopBedrockPos() : null);
        syncScanStatus();
    }

    // ---------------- Tick ----------------

    @Override
    public void update() {
        super.update();
        World world = getWorld();
        if (world == null || world.isRemote || !isStructureFormed()) return;

        if (getOffsetTimer() % SCAN_INTERVAL_TICKS == 0) {
            refreshFromScanner();
        }

        boolean stop = state.getBedrockLayers() == 0
                || state.isVoidBreachOpen()
                || state.getDestroyedCount() >= MAX_DEPTH;

        if (stop) {
            boolean changed = false;
            if (state.getDestroyedCount() != 0
                    && (state.getBedrockLayers() == 0 || state.isVoidBreachOpen())) {
                state.setDestroyedCount(0);
                changed = true;
            }
            if (recipeMapWorkable.isWorkingEnabled() || recipeMapWorkable.isActive()) {
                recipeMapWorkable.setWorkingEnabled(false);
                recipeMapWorkable.invalidate();
                changed = true;
            }
            if (changed) syncScanStatus();
        }
    }

    /** Callback из BedrockCrusherRecipeLogic.completeRecipe(). */
    public void onRecipeCompleted() {
        World world = getWorld();
        if (world == null || world.isRemote || !isStructureFormed()) return;

        if (!state.canMine()) return;
        BlockPos target = state.getNextBlockPos();
        if (target == null) return;

        if (world.getBlockState(target).getBlock() == Blocks.BEDROCK) {
            world.setBlockState(target, Blocks.AIR.getDefaultState(), 3);
            state.setDestroyedCount(state.getDestroyedCount() + 1);
        }

        refreshFromScanner();
    }

    // ---------------- GUI ----------------

    @Override
    public void addDisplayText(List<ITextComponent> textList) {
        super.addDisplayText(textList);
        if (!isStructureFormed()) return;

        if (state.getNextBlockPos() != null) {
            BlockPos p = state.getNextBlockPos();
            textList.add(line("gtvoidtech.gui.bedrock.found",
                    " " + p.getX() + ", " + p.getY() + ", " + p.getZ(),
                    TextFormatting.GREEN, TextFormatting.WHITE));
        } else {
            BlockPos sp = state.getScannerPos();
            String coords = sp != null ? (sp.getX() + ", " + sp.getY() + ", " + sp.getZ()) : "?";
            textList.add(line("gtvoidtech.gui.bedrock.not_found",
                    " (" + coords + ")",
                    TextFormatting.RED, TextFormatting.GRAY));
        }

        textList.add(line("gtvoidtech.gui.bedrock.layers",
                ": " + state.getBedrockLayers(),
                TextFormatting.GRAY, TextFormatting.AQUA));

        textList.add(line("gtvoidtech.gui.bedrock.destroyed",
                ": " + state.getDestroyedCount() + "/" + MAX_DEPTH,
                TextFormatting.GRAY, TextFormatting.WHITE));

        if (!recipeMapWorkable.isActive() && recipeMapWorkable.isWorkingEnabled()) {
            textList.add(new TextComponentTranslation("gtvoidtech.gui.bedrock.need_fluid")
                    .setStyle(new Style().setColor(TextFormatting.YELLOW)));
        }
    }

    private static ITextComponent line(String key, String suffix,
                                       TextFormatting keyColor, TextFormatting valueColor) {
        ITextComponent head = new TextComponentTranslation(key);
        head.getStyle().setColor(keyColor);
        ITextComponent tail = new TextComponentString(suffix);
        tail.getStyle().setColor(valueColor);
        return head.appendSibling(tail);
    }

    // ---------------- Sync ----------------

    private void syncScanStatus() {
        if (getWorld() == null || getWorld().isRemote) return;
        if (state.contentEquals(lastSynced)) return;

        writeCustomData(BedrockCrusherSyncCodec.DATA_ID,
                buf -> BedrockCrusherSyncCodec.write(state, buf));

        // Обновляем snapshot для следующего diff
        lastSynced.setDestroyedCount(state.getDestroyedCount());
        lastSynced.setBedrockLayers(state.getBedrockLayers());
        lastSynced.setVoidBreachOpen(state.isVoidBreachOpen());
        lastSynced.setNextBlockPos(state.getNextBlockPos());
        lastSynced.setScannerPos(state.getScannerPos());
    }

    @Override
    public void receiveCustomData(int dataId, PacketBuffer buf) {
        super.receiveCustomData(dataId, buf);
        if (dataId == BedrockCrusherSyncCodec.DATA_ID) {
            BedrockCrusherSyncCodec.read(state, buf);
        }
    }

    // ---------------- Structure / render ----------------

    @Override
    protected @NotNull BlockPattern createStructurePattern() {
        return BedrockCrusherStructure.create(selfPredicate());
    }

    @Override
    public boolean isParallel() { return false; }

    @Override
    public boolean isTiered() { return true; }

    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart part) {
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