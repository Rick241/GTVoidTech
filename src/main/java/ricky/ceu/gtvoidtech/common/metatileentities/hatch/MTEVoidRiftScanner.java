package ricky.ceu.gtvoidtech.common.metatileentities.hatch;

import java.util.List;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockAbilityPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;
import gregtech.common.metatileentities.multi.multiblockpart.MetaTileEntityMultiblockPart;

import ricky.ceu.gtvoidtech.api.capability.IVoidRiftScanner;
import ricky.ceu.gtvoidtech.api.render.VTTextures;

public class MTEVoidRiftScanner extends MetaTileEntityMultiblockPart
                                implements IMultiblockAbilityPart<MTEVoidRiftScanner>, IVoidRiftScanner {

    public static final MultiblockAbility<MTEVoidRiftScanner> VOID_RIFT_SCANNER_ABILITY = new MultiblockAbility<>(
            "void_rift_scanner");

    public static final int SCAN_DEPTH = 5;

    private boolean voidBreachOpen = false;
    private int bedrockLayersBelow = 0;
    private BlockPos topBedrockPos = null;

    public MTEVoidRiftScanner(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId, 7);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new MTEVoidRiftScanner(metaTileEntityId);
    }

    @Override
    public void update() {
        super.update();
        if (getWorld() != null && !getWorld().isRemote && getOffsetTimer() % 20 == 0) {
            scanBelow();
        }
    }

    /**
     * Сканирует 5 блоков строго под собой.
     * Возвращает true, если путь вниз свободен и выходит за пределы нижнего слоя мира (Y < 0 — дыра в Пустоту).
     */
    public boolean scanBelow() {
        World world = getWorld();
        if (world == null) {
            this.voidBreachOpen = false;
            this.bedrockLayersBelow = 0;
            this.topBedrockPos = null;
            return false;
        }

        BlockPos origin = getPos();
        int bedrockCount = 0;
        BlockPos firstBedrock = null;
        boolean reachedVoid = false;
        boolean pathBlocked = false;

        for (int dy = 1; dy <= SCAN_DEPTH; dy++) {
            BlockPos checkPos = origin.down(dy);

            // Проверка выхода за нижнюю границу мира (Y < 0 или вне высоты мира)
            if (checkPos.getY() < 0 || world.isOutsideBuildHeight(checkPos)) {
                if (!pathBlocked) {
                    reachedVoid = true;
                }
                break;
            }

            IBlockState state = world.getBlockState(checkPos);
            if (state.getBlock() == Blocks.BEDROCK) {
                bedrockCount++;
                pathBlocked = true;
                if (firstBedrock == null) {
                    firstBedrock = checkPos;
                }
            } else if (!world.isAirBlock(checkPos)) {
                pathBlocked = true;
            }
        }

        this.bedrockLayersBelow = bedrockCount;
        this.topBedrockPos = firstBedrock;
        this.voidBreachOpen = reachedVoid && bedrockCount == 0;
        return this.voidBreachOpen;
    }

    /**
     * Истина, если под блоком открыта прямая дыра в Пустоту (за пределы мира)
     */
    public boolean hasVoidBreach() {
        return this.voidBreachOpen;
    }

    /**
     * Количество слоёв бедрока в пределах 5 блоков под сканером
     */
    public int getBedrockLayersBelow() {
        return this.bedrockLayersBelow;
    }

    /**
     * Позиция самого верхнего слоя бедрока под сканером (или null, если бедрока нет)
     */
    @Nullable
    public BlockPos getTopBedrockPos() {
        return this.topBedrockPos;
    }

    @Override
    public MultiblockAbility<MTEVoidRiftScanner> getAbility() {
        return VOID_RIFT_SCANNER_ABILITY;
    }

    @Override
    public void registerAbilities(List<MTEVoidRiftScanner> abilityList) {
        abilityList.add(this);
    }

    @Override
    public ICubeRenderer getBaseTexture() {
        return Textures.SOLID_STEEL_CASING;
    }

    @Override
    public void renderMetaTileEntity(codechicken.lib.render.CCRenderState renderState,
                                     codechicken.lib.vec.Matrix4 translation,
                                     codechicken.lib.render.pipeline.IVertexOperation[] pipeline) {
        super.renderMetaTileEntity(renderState, translation, pipeline);
        VTTextures.VOID_SCANNER_OVERLAY.renderOrientedState(
                renderState, translation, pipeline, getFrontFacing(), voidBreachOpen, true);
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, @NotNull List<String> tooltip,
                               boolean advanced) {
        super.addInformation(stack, world, tooltip, advanced);
        tooltip.add(I18n.format("gtvoidtech.machine.void_rift_scanner.tooltip.1"));
        tooltip.add(I18n.format("gtvoidtech.machine.void_rift_scanner.tooltip.2"));
    }

    @Override
    protected boolean openGUIOnRightClick() {
        return false;
    }

    @Override
    protected gregtech.api.gui.ModularUI createUI(net.minecraft.entity.player.EntityPlayer entityPlayer) {
        return null;
    }
}
