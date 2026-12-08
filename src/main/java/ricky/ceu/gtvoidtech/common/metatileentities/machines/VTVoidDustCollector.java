package ricky.ceu.gtvoidtech.common.metatileentities.machines;

import static gregtech.api.GTValues.UV;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.GTValues;
import gregtech.api.capability.GregtechDataCodes;
import gregtech.api.capability.IEnergyContainer;
import gregtech.api.capability.impl.EnergyContainerList;
import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.ModularUI;
import gregtech.api.gui.widgets.AdvancedTextWidget;
import gregtech.api.gui.widgets.IndicatorImageWidget;
import gregtech.api.gui.widgets.ScrollableListWidget;
import gregtech.api.gui.widgets.ToggleButtonWidget;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.metatileentity.multiblock.MultiblockWithDisplayBase;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.pattern.MultiblockShapeInfo;
import gregtech.api.pattern.PatternMatchContext;
import gregtech.api.unification.material.Materials;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.common.blocks.BlockGlassCasing;
import gregtech.common.blocks.MetaBlocks;
import gregtech.common.metatileentities.MetaTileEntities;
import gregtech.core.sound.GTSoundEvents;

import ricky.ceu.gtvoidtech.api.render.VTTextures;
import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.BlockRotatableTierCasing;
import ricky.ceu.gtvoidtech.common.block.blocks.VTActiveBlockCasing;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;
import ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities;
import ricky.ceu.gtvoidtech.common.metatileentities.hatch.MTEVoidFilterBlock;
import ricky.ceu.gtvoidtech.common.metatileentities.hatch.MTEVoidRiftScanner;

public class VTVoidDustCollector extends MultiblockWithDisplayBase {

    private gregtech.api.capability.IMultipleTankHandler inputFluidInventory;
    private gregtech.api.capability.IMultipleTankHandler outputFluidInventory;

    public static final int GEL_PER_CYCLE = 1000;
    public static final int CYCLE_DURATION = 1200;
    public static final long EU_PER_TICK = GTValues.VA[UV];

    private IEnergyContainer energyContainer;
    private int progressTicks = 0;
    private boolean isActive = false;
    private boolean workingEnabled = true;
    private boolean voidRiftOpen = false;

    public VTVoidDustCollector(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new VTVoidDustCollector(metaTileEntityId);
    }

    @Override
    protected void formStructure(PatternMatchContext context) {
        super.formStructure(context);
        this.energyContainer = new EnergyContainerList(getAbilities(MultiblockAbility.INPUT_ENERGY));
        this.inputFluidInventory = new gregtech.api.capability.impl.FluidTankList(true,
                getAbilities(MultiblockAbility.IMPORT_FLUIDS));
        this.outputFluidInventory = new gregtech.api.capability.impl.FluidTankList(true,
                getAbilities(MultiblockAbility.EXPORT_FLUIDS));

        BlockPos controllerPos = getPos();
        EnumFacing controllerFront = getFrontFacing();

        for (MTEVoidFilterBlock filter : getAbilities(MTEVoidFilterBlock.VOID_FILTER_ABILITY)) {
            BlockPos filterPos = filter.getPos();
            EnumFacing outward = getOutwardFacing(controllerPos, filterPos, controllerFront);
            if (filter.getFrontFacing() != outward) {
                filter.setFrontFacing(outward);
            }
        }

        checkVoidRift();
    }

    private EnumFacing getOutwardFacing(BlockPos controller, BlockPos filterPos, EnumFacing controllerFront) {
        int dx = filterPos.getX() - controller.getX();
        int dz = filterPos.getZ() - controller.getZ();

        switch (controllerFront) {
            case NORTH:
                if (dx < 0) return EnumFacing.WEST;
                if (dx > 0) return EnumFacing.EAST;
                if (dz < 0) return EnumFacing.NORTH;
                return EnumFacing.SOUTH;
            case SOUTH:
                if (dx < 0) return EnumFacing.EAST;
                if (dx > 0) return EnumFacing.WEST;
                if (dz > 0) return EnumFacing.SOUTH;
                return EnumFacing.NORTH;
            case WEST:
                if (dz < 0) return EnumFacing.NORTH;
                if (dz > 0) return EnumFacing.SOUTH;
                if (dx < 0) return EnumFacing.WEST;
                return EnumFacing.EAST;
            case EAST:
                if (dz < 0) return EnumFacing.SOUTH;
                if (dz > 0) return EnumFacing.NORTH;
                if (dx > 0) return EnumFacing.EAST;
                return EnumFacing.WEST;
            default:
                return controllerFront.getOpposite();
        }
    }

    @Override
    public void invalidateStructure() {
        super.invalidateStructure();
        this.energyContainer = null;
        this.inputFluidInventory = null;
        this.outputFluidInventory = null;
        this.isActive = false;
        this.progressTicks = 0;
    }

    @Override
    public SoundEvent getSound() {
        return GTSoundEvents.COOLING;
    }

    @Override
    protected void updateFormedValid() {
        if (getWorld() == null || getWorld().isRemote) return;

        if (getOffsetTimer() % 20 == 0) {
            checkVoidRift();
            this.energyContainer = new EnergyContainerList(getAbilities(MultiblockAbility.INPUT_ENERGY));
        }

        boolean canWork = workingEnabled && voidRiftOpen && areAllFiltersValid() && hasInputGel() && canFitOutput() &&
                hasEnoughEnergy();

        if (!canWork) {
            setCollectorActive(false);
            return;
        }

        long consumed = energyContainer.changeEnergy(-EU_PER_TICK);
        if (consumed == 0) {
            setCollectorActive(false);
            return;
        }

        setCollectorActive(true);

        progressTicks++;
        if (progressTicks >= CYCLE_DURATION) {
            progressTicks = 0;
            completeCollectionCycle();
        }
    }

    private boolean hasInputGel() {
        if (inputFluidInventory == null) return false;
        net.minecraftforge.fluids.FluidStack req = VTMaterials.void_capture_gel.getFluid(GEL_PER_CYCLE);
        net.minecraftforge.fluids.FluidStack drained = inputFluidInventory.drain(req, false);
        return drained != null && drained.amount >= GEL_PER_CYCLE;
    }

    private void setCollectorActive(boolean active) {
        if (this.isActive != active) {
            this.isActive = active;
            setVentsActive(active);
            markDirty();

            if (getWorld() != null && !getWorld().isRemote) {
                writeCustomData(GregtechDataCodes.WORKABLE_ACTIVE, buf -> buf.writeBoolean(active));
                scheduleRenderUpdate();
            }
        }
    }

    private void setVentsActive(boolean active) {
        World world = getWorld();
        if (world == null || world.isRemote || !isStructureFormed()) return;

        IBlockState fromState = getVentCasingState(!active);
        IBlockState toState = getVentCasingState(active);

        BlockPos controllerPos = getPos();
        for (BlockPos checkPos : BlockPos.getAllInBoxMutable(
                controllerPos.add(-8, -1, -8),
                controllerPos.add(8, 10, 8))) {

            if (world.getBlockState(checkPos).equals(fromState)) {
                world.setBlockState(checkPos, toState, 2);
            }
        }
    }

    private static IBlockState getVentCasingState(boolean active) {
        return VTMetaBlocks.ACTIVE_BLOCK_CASING.getState(
                active ? VTActiveBlockCasing.CasingType.VENT_CASING_ACTIVE :
                        VTActiveBlockCasing.CasingType.VENT_CASING);
    }

    private static IBlockState getVentCasingState() {
        return getVentCasingState(false);
    }

    private boolean hasEnoughEnergy() {
        if (energyContainer == null) return false;
        return energyContainer.getEnergyStored() >= EU_PER_TICK;
    }

    private void completeCollectionCycle() {
        if (inputFluidInventory == null || outputFluidInventory == null) return;
        net.minecraftforge.fluids.FluidStack req = VTMaterials.void_capture_gel.getFluid(GEL_PER_CYCLE);
        net.minecraftforge.fluids.FluidStack drained = inputFluidInventory.drain(req, true);
        if (drained != null && drained.amount >= GEL_PER_CYCLE) {
            outputFluidInventory.fill(VTMaterials.void_saturated_gel.getFluid(GEL_PER_CYCLE), true);
            for (MTEVoidFilterBlock filterBlock : getAbilities(MTEVoidFilterBlock.VOID_FILTER_ABILITY)) {
                filterBlock.damageFilter(1);
            }
        }
        markDirty();
    }

    private boolean areAllFiltersValid() {
        List<MTEVoidFilterBlock> filters = getAbilities(MTEVoidFilterBlock.VOID_FILTER_ABILITY);
        if (filters.size() != 6) return false;
        for (MTEVoidFilterBlock filter : filters) {
            if (!filter.hasValidFilter()) return false;
        }
        return true;
    }

    private boolean canFitOutput() {
        if (outputFluidInventory == null) return false;
        net.minecraftforge.fluids.FluidStack out = VTMaterials.void_saturated_gel.getFluid(GEL_PER_CYCLE);
        return outputFluidInventory.fill(out, false) == GEL_PER_CYCLE;
    }

    private void checkVoidRift() {
        List<MTEVoidRiftScanner> scanners = getAbilities(MTEVoidRiftScanner.VOID_RIFT_SCANNER_ABILITY);
        if (scanners.isEmpty()) {
            this.voidRiftOpen = false;
            return;
        }
        this.voidRiftOpen = scanners.get(0).scanBelow();
    }

    @Override
    protected ModularUI.Builder createUITemplate(EntityPlayer entityPlayer) {
        ModularUI.Builder builder = ModularUI.builder(GuiTextures.BACKGROUND, 198, 224);

        builder.image(4, 4, 190, 136, GuiTextures.DISPLAY);

        builder.widget(new IndicatorImageWidget(174, 120, 17, 17, getLogo())
                .setWarningStatus(getWarningLogo(), this::addWarningText)
                .setErrorStatus(getErrorLogo(), this::addErrorText));

        ScrollableListWidget textList = new ScrollableListWidget(8, 8, 162, 128);
        textList.addWidget(new AdvancedTextWidget(0, 0, this::addDisplayText, 0xFFFFFF).setMaxWidthLimit(160));
        builder.widget(textList);

        builder.widget(new ToggleButtonWidget(173, 99, 18, 18,
                GuiTextures.BUTTON_POWER, () -> workingEnabled, val -> {
                    workingEnabled = val;
                    markDirty();
                }));

        builder.bindPlayerInventory(entityPlayer.inventory, GuiTextures.SLOT, 18, 144);
        return builder;
    }

    @Override
    protected void addDisplayText(List<ITextComponent> textList) {
        super.addDisplayText(textList);
        if (!isStructureFormed()) return;

        int percent = (int) ((progressTicks * 100L) / CYCLE_DURATION);
        textList.add(new TextComponentString(
                TextFormatting.GRAY + "Прогресс: " + TextFormatting.AQUA + percent + "% (" + (progressTicks / 20) +
                        " / 60 сек)"));

        textList.add(new TextComponentString(
                voidRiftOpen ? TextFormatting.DARK_PURPLE + I18n.format("gtvoidtech.gui.void_collector.rift_open") :
                        TextFormatting.RED + I18n.format("gtvoidtech.gui.void_collector.rift_blocked")));
        textList.add(new TextComponentString(
                areAllFiltersValid() ? TextFormatting.GREEN + I18n.format("gtvoidtech.gui.void_collector.filter_ok") :
                        TextFormatting.RED + I18n.format("gtvoidtech.gui.void_collector.filter_missing")));

        if (!hasInputGel()) {
            textList.add(new TextComponentString(
                    TextFormatting.YELLOW + I18n.format("gtvoidtech.gui.void_collector.no_gel")));
        }

        if (!canFitOutput()) {
            textList.add(new TextComponentString(
                    TextFormatting.YELLOW + I18n.format("gtvoidtech.gui.void_collector.buffer_full")));
        }
    }

    @Override
    protected @NotNull BlockPattern createStructurePattern() {
        gregtech.api.pattern.TraceabilityPredicate hatches = metaTileEntities(
                MetaTileEntities.ENERGY_INPUT_HATCH[GTValues.UV])
                        .setMinGlobalLimited(1).setMaxGlobalLimited(3).setPreviewCount(1)
                        .or(abilities(MultiblockAbility.MAINTENANCE_HATCH).setExactLimit(1).setPreviewCount(1))
                        .or(abilities(MultiblockAbility.IMPORT_FLUIDS).setExactLimit(1).setPreviewCount(1))
                        .or(abilities(MultiblockAbility.EXPORT_FLUIDS).setExactLimit(1).setPreviewCount(1));

        return FactoryBlockPattern.start()
                .aisle("FNNNNNNNNF", "FNCCCNGGGF", "FNCCCNGGGF", "FNVVVNGGGF", "FNNNNNNNNF", "N  N N N N")
                .aisle("NCCCCNCCCN", "N    C   G", "N    C   G", "NCMMMC   G", "NCCCCNCCCN", "NNNNNNNNNN")
                .aisle("NCCCCNCCCN", "W    CT  G", "W    CM  G", "VBBBBCBBBV", "NCCCCNCCCN", "NNNNNNNNNN")
                .aisle("NCCRCNCCCN", "W  C CT  G", "W  CCPP  G", "VBBBBBBBBV", "NCCCCNCCCN", "NNNNNNNNNN")
                .aisle("NCCCCNCCCN", "W    CT  G", "W    CM  G", "VBBBBCBBBV", "NCCCCNCCCN", "NNNNNNNNNN")
                .aisle("NCCCCNCCCN", "N    C   G", "N    C   G", "NCMMMC   G", "NCCCCNCCCN", "NNNNNNNNNN")
                .aisle("FNNNNNNNNF", "FNCSCNGGGF", "FNCCCNGGGF", "FNVVVNGGGF", "FNNNNNNNNF", "N  N N N N")

                .where('S', selfPredicate())
                .where('C', states(getTritaniumCasingState()).setMinGlobalLimited(45).or(hatches))
                .where('N', states(getTriniumCasingState()))
                .where('F', frames(Materials.Trinium))
                .where('T', frames(Materials.Tritanium))
                .where('G', states(getGlassState()))
                .where('V', states(getVentCasingState(false), getVentCasingState(true)).setExactLimit(12))
                .where('W', abilities(MTEVoidFilterBlock.VOID_FILTER_ABILITY).setExactLimit(6))
                .where('R', abilities(MTEVoidRiftScanner.VOID_RIFT_SCANNER_ABILITY).setExactLimit(1))
                .where('M', states(getAllMotorCasingStates()))
                .where('P', states(getAllPumpCasingStates()))
                .where('B', states(getTungstensteelPipeState()))
                .where('#', air())
                .where(' ', any())
                .build();
    }

    private static IBlockState getTritaniumCasingState() {
        return VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getState(
                VTBlockLargeMultiblockCasing.CasingType.TRITANIUM_CASING);
    }

    private static IBlockState getTriniumCasingState() {
        return VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getState(
                VTBlockLargeMultiblockCasing.CasingType.TRINIUM_CASING);
    }

    private static IBlockState getTungstensteelPipeState() {
        return MetaBlocks.BOILER_CASING.getState(
                gregtech.common.blocks.BlockBoilerCasing.BoilerCasingType.TUNGSTENSTEEL_PIPE);
    }

    private static IBlockState[] getAllMotorCasingStates() {
        BlockRotatableTierCasing.CasingTier[] tiers = BlockRotatableTierCasing.CasingTier.values();
        IBlockState[] result = new IBlockState[tiers.length];
        for (int i = 0; i < tiers.length; i++) {
            result[i] = VTMetaBlocks.MOTOR_CASING.getState(tiers[i]);
        }
        return result;
    }

    @Override
    public List<MultiblockShapeInfo> getMatchingShapes() {
        ArrayList<MultiblockShapeInfo> shapes = new ArrayList<>();

        // Безопасное получение фреймов
        IBlockState triniumFrame = Blocks.AIR.getDefaultState();
        IBlockState tritaniumFrame = Blocks.AIR.getDefaultState();

        if (MetaBlocks.FRAMES.get(Materials.Trinium) != null) {
            triniumFrame = MetaBlocks.FRAMES.get(Materials.Trinium).getBlock(Materials.Trinium);
        }
        if (MetaBlocks.FRAMES.get(Materials.Tritanium) != null) {
            tritaniumFrame = MetaBlocks.FRAMES.get(Materials.Tritanium).getBlock(Materials.Tritanium);
        }

        shapes.add(MultiblockShapeInfo.builder()
                .aisle("FNNNNNNNNF", "FNCCCNGGGF", "FNCCCNGGGF", "FNVVVNGGGF", "FNNNNNNNNF", "N  N N N N")
                .aisle("NCCCCNCCCN", "N    C   G", "N    C   G", "NCMMMC   G", "NCCCCNCCCN", "NNNNNNNNNN")
                .aisle("NCCCCNCCCN", "W    CT  G", "W    CM  G", "VBBBBCBBBV", "NCCCCNCCCN", "NNNNNNNNNN")
                .aisle("NCCRCNCCCN", "W  C CT  G", "W  CCPP  G", "VBBBBBBBBV", "NCCCCNCCCN", "NNNNNNNNNN")
                .aisle("NCCCCNCCCN", "W    CT  G", "W    CM  G", "VBBBBCBBBV", "NCCCCNCCCN", "NNNNNNNNNN")
                .aisle("NCCCCNCCCN", "N    C   G", "N    C   G", "NCMMMC   G", "NCCCCNCCCN", "NNNNNNNNNN")
                .aisle("FNNNNNNNNF", "FNISONGGGF", "FNEHCNGGGF", "FNVVVNGGGF", "FNNNNNNNNF", "N  N N N N")

                .where('S', VTMetaTileEntities.VOID_DUST_COLLECTOR, EnumFacing.SOUTH)
                .where('I', MetaTileEntities.FLUID_IMPORT_HATCH[UV], EnumFacing.SOUTH)
                .where('O', MetaTileEntities.FLUID_EXPORT_HATCH[UV], EnumFacing.SOUTH)
                .where('C', getTritaniumCasingState())
                .where('N', getTriniumCasingState())
                .where('F', triniumFrame)
                .where('T', tritaniumFrame)
                .where('G', getGlassState())
                .where('V', getVentCasingState())
                .where('W', VTMetaTileEntities.VOID_FILTER_BLOCK, EnumFacing.WEST)
                .where('R', VTMetaTileEntities.VOID_RIFT_SCANNER, EnumFacing.DOWN)
                .where('M', VTMetaBlocks.MOTOR_CASING.getState(BlockRotatableTierCasing.CasingTier.LV))
                .where('P', VTMetaBlocks.PUMP_CASING.getState(BlockRotatableTierCasing.CasingTier.LV))
                .where('B', getTungstensteelPipeState())
                .where(' ', Blocks.AIR.getDefaultState())
                .where('E', MetaTileEntities.ENERGY_INPUT_HATCH[UV], EnumFacing.SOUTH)
                .where('H', MetaTileEntities.MAINTENANCE_HATCH, EnumFacing.SOUTH)
                .build());
        return shapes;
    }

    private static IBlockState[] getAllPumpCasingStates() {
        BlockRotatableTierCasing.CasingTier[] tiers = BlockRotatableTierCasing.CasingTier.values();
        IBlockState[] result = new IBlockState[tiers.length];
        for (int i = 0; i < tiers.length; i++) {
            result[i] = VTMetaBlocks.PUMP_CASING.getState(tiers[i]);
        }
        return result;
    }

    private static IBlockState getGlassState() {
        return MetaBlocks.TRANSPARENT_CASING.getState(BlockGlassCasing.CasingType.LAMINATED_GLASS);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart sourcePart) {
        return VTTextures.VOID_DUST_COLLECTOR_CASING;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void renderMetaTileEntity(codechicken.lib.render.CCRenderState renderState,
                                     codechicken.lib.vec.Matrix4 translation,
                                     codechicken.lib.render.pipeline.IVertexOperation[] pipeline) {
        super.renderMetaTileEntity(renderState, translation, pipeline);
        this.getFrontOverlay().renderOrientedState(renderState, translation, pipeline,
                getFrontFacing(), isActive(), workingEnabled);
    }

    @SideOnly(Side.CLIENT)
    @NotNull
    @Override
    protected ICubeRenderer getFrontOverlay() {
        return VTTextures.VOID_DUST_COLLECTOR_OVERLAY;
    }

    @Override
    public boolean isActive() {
        return super.isActive() && this.isActive;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);
        data.setInteger("ProgressTicks", progressTicks);
        data.setBoolean("IsActive", isActive);
        data.setBoolean("WorkingEnabled", workingEnabled);
        return data;
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        if (data.hasKey("ProgressTicks")) progressTicks = data.getInteger("ProgressTicks");
        if (data.hasKey("IsActive")) isActive = data.getBoolean("IsActive");
        if (data.hasKey("WorkingEnabled")) workingEnabled = data.getBoolean("WorkingEnabled");
    }

    @Override
    public void receiveCustomData(int dataId, net.minecraft.network.PacketBuffer buf) {
        super.receiveCustomData(dataId, buf);
        if (dataId == GregtechDataCodes.WORKABLE_ACTIVE) {
            this.isActive = buf.readBoolean();
            scheduleRenderUpdate();
        }
    }

    @Override
    public void writeInitialSyncData(net.minecraft.network.PacketBuffer buf) {
        super.writeInitialSyncData(buf);
        buf.writeBoolean(this.isActive);
    }

    @Override
    public void receiveInitialSyncData(net.minecraft.network.PacketBuffer buf) {
        super.receiveInitialSyncData(buf);
        this.isActive = buf.readBoolean();
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, @NotNull List tooltip, boolean advanced) {
        super.addInformation(stack, world, tooltip, advanced);
        tooltip.add(I18n.format("gtvoidtech.machine.void_dust_collector.tooltip.1"));
        tooltip.add(I18n.format("gtvoidtech.machine.void_dust_collector.tooltip.2"));
    }

    protected void addWarningText(List<ITextComponent> textList) {
        if (!hasEnoughEnergy()) {
            textList.add(new TextComponentString(
                    TextFormatting.YELLOW + I18n.format("gtvoidtech.gui.void_collector.no_energy")));
        }
        if (!hasInputGel()) {
            textList.add(new TextComponentString(
                    TextFormatting.YELLOW + I18n.format("gtvoidtech.gui.void_collector.no_gel")));
        }
        if (!canFitOutput()) {
            textList.add(new TextComponentString(
                    TextFormatting.YELLOW + I18n.format("gtvoidtech.gui.void_collector.buffer_full")));
        }
    }
}
