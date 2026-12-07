package ricky.ceu.gtvoidtech.common.metatileentities.machines;

import java.util.ArrayList;
import java.util.List;

import gregtech.api.capability.GregtechDataCodes;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.GTValues;
import gregtech.api.capability.IEnergyContainer;
import gregtech.api.capability.impl.EnergyContainerList;
import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.ModularUI;
import gregtech.api.gui.widgets.AdvancedTextWidget;
import gregtech.api.gui.widgets.IndicatorImageWidget;
import gregtech.api.gui.widgets.ProgressWidget;
import gregtech.api.gui.widgets.ScrollableListWidget;
import gregtech.api.gui.widgets.SlotWidget;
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
import gregtech.api.unification.OreDictUnifier;
import gregtech.api.unification.material.Materials;
import gregtech.api.unification.ore.OrePrefix;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.common.blocks.BlockGlassCasing;
import gregtech.common.blocks.MetaBlocks;
import gregtech.common.metatileentities.MetaTileEntities;

import ricky.ceu.gtvoidtech.api.render.VTTextures;
import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTActiveBlockCasing;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;
import ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities;
import ricky.ceu.gtvoidtech.common.metatileentities.hatch.MTEVoidFilterBlock;
import ricky.ceu.gtvoidtech.common.metatileentities.hatch.MTEVoidRiftScanner;

public class VTVoidDustCollector extends MultiblockWithDisplayBase {

    public static final int CYCLE_DURATION = 1200;
    public static final long EU_PER_TICK = GTValues.VA[GTValues.UV];

    private final ItemStackHandler outputBuffer = new ItemStackHandler(9) {

        @Override
        protected void onContentsChanged(int slot) {
            markDirty();
        }
    };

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
        checkVoidRift();
    }

    @Override
    public void invalidateStructure() {
        super.invalidateStructure();
        this.energyContainer = null;
        this.isActive = false;
        this.progressTicks = 0;
    }

    @Override
    protected void updateFormedValid() {
        if (getWorld() == null || getWorld().isRemote) return;

        if (getOffsetTimer() % 20 == 0) {
            checkVoidRift();
            // Периодически обновляем список энергетических люков
            this.energyContainer = new EnergyContainerList(getAbilities(MultiblockAbility.INPUT_ENERGY));
        }

        boolean canWork = workingEnabled
                && voidRiftOpen
                && areAllFiltersValid()
                && canFitOutput()
                && hasEnoughEnergy();

        if (!canWork) {
            if (isActive) {
                isActive = false;
                setVentsActive(false);
                markDirty();
            }
            return;
        }

        // Энергии хватает — тратим и работаем
        long consumed = energyContainer.changeEnergy(-EU_PER_TICK);
        if (consumed == 0) {
            // На всякий случай: если changeEnergy ничего не снял — останавливаемся
            if (isActive) {
                isActive = false;
                setVentsActive(false);
                markDirty();
            }
            return;
        }

        if (!isActive) {
            isActive = true;
            setVentsActive(true);
            markDirty();
        }

        progressTicks++;
        if (progressTicks >= CYCLE_DURATION) {
            progressTicks = 0;
            completeCollectionCycle();
        }
    }

    private void setVentsActive(boolean active) {
        World world = getWorld();
        if (world == null || world.isRemote || !isStructureFormed()) return;

        IBlockState fromState = getVentCasingState(!active);
        IBlockState toState = getVentCasingState(active);

        BlockPos controllerPos = getPos();
        // Поиск в пределах структуры
        for (BlockPos checkPos : BlockPos.getAllInBoxMutable(
                controllerPos.add(-6, -1, -6),
                controllerPos.add(6, 9, 6))) {

            if (world.getBlockState(checkPos).equals(fromState)) {
                world.setBlockState(checkPos, toState, 2);
            }
        }
    }

    private boolean hasEnoughEnergy() {
        if (energyContainer == null) return false;
        // Строгая проверка: должно быть достаточно энергии на этот тик
        return energyContainer.getEnergyStored() >= EU_PER_TICK;
    }

    private void completeCollectionCycle() {
        ItemStack tinyVoidEther = OreDictUnifier.get(OrePrefix.dustTiny, VTMaterials.vd, 1);
        ItemStack remainder = ItemHandlerHelper.insertItemStacked(outputBuffer, tinyVoidEther, false);
        if (remainder.isEmpty()) {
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
        ItemStack test = OreDictUnifier.get(OrePrefix.dustTiny, VTMaterials.vd, 1);
        return !test.isEmpty() && ItemHandlerHelper.insertItemStacked(outputBuffer, test, true).isEmpty();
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

        builder.image(4, 4, 190, 74, GuiTextures.DISPLAY);
        builder.widget(new IndicatorImageWidget(174, 58, 17, 17, getLogo())
                .setWarningStatus(getWarningLogo(), this::addWarningText)
                .setErrorStatus(getErrorLogo(), this::addErrorText));

        ScrollableListWidget textList = new ScrollableListWidget(8, 8, 162, 66);
        textList.addWidget(new AdvancedTextWidget(0, 0, this::addDisplayText, 0xFFFFFF).setMaxWidthLimit(160));
        builder.widget(textList);

        builder.widget(new ToggleButtonWidget(173, 37, 18, 18,
                GuiTextures.BUTTON_POWER, () -> workingEnabled, val -> {
                    workingEnabled = val;
                    markDirty();
                }));

        builder.widget(new ProgressWidget(
                () -> (double) progressTicks / CYCLE_DURATION,
                26, 102, 22, 22,
                GuiTextures.PROGRESS_BAR_ARROW, ProgressWidget.MoveType.HORIZONTAL));

        int slotIdx = 0;
        for (int row = 0; row != 3; row++) {
            for (int col = 0; col != 3; col++) {
                builder.widget(new SlotWidget(outputBuffer, slotIdx++, 72 + col * 18, 86 + row * 18, true, false)
                        .setBackgroundTexture(GuiTextures.SLOT, GuiTextures.DUST_OVERLAY));
            }
        }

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
        if (!canFitOutput()) {
            textList.add(new TextComponentString(
                    TextFormatting.YELLOW + I18n.format("gtvoidtech.gui.void_collector.buffer_full")));
        }
    }

    @Override
    protected @NotNull BlockPattern createStructurePattern() {
        return FactoryBlockPattern.start()
                // Z = 0
                .aisle("CCCCCCC", "CCCCCCC", "CCCCCCC", "#######", "#######", "#######", "#######", "#######")
                // Z = 1
                .aisle("CCCCCCC", "C#####C", "C#####C", "#CGGGC#", "#CGVGC#", "#CGGGC#", "#CCCCC#", "#######")
                // Z = 2
                .aisle("CCCCCCC", "W#####W", "C#####C", "#G###G#", "#GV#VG#", "#G###G#", "#C###C#", "##CCC##")
                // Z = 3 (в центре по оси X=3, Z=3 идёт внутренняя труба T из триниевых каркасов от Y=1 до Y=6)
                // Z = 3 (центр пола Y=0 — блок-сканер разлома R)
                .aisle("CCCRCCC", "W##T##W", "C##T##C", "#G#T#G#", "#G#T#G#", "#G#T#G#", "#C#T#C#", "##CCC##")

                // Z = 4
                .aisle("CCCCCCC", "W#####W", "C#####C", "#G###G#", "#GV#VG#", "#G###G#", "#C###C#", "##CCC##")
                // Z = 5
                .aisle("CCCCCCC", "C#####C", "C#####C", "#CGGGC#", "#CGVGC#", "#CGGGC#", "#CCCCC#", "#######")
                // Z = 6
                .aisle("CCCSCCC", "CCCCCCC", "CCCCCCC", "#######", "#######", "#######", "#######", "#######")
                .where('S', selfPredicate())
                .where('C', states(getTritaniumCasingState())
                        .setMinGlobalLimited(80)
                        .or(abilities(MultiblockAbility.INPUT_ENERGY).setMinGlobalLimited(1).setMaxGlobalLimited(2))
                        .or(abilities(MultiblockAbility.MAINTENANCE_HATCH).setExactLimit(1)))
                .where('T', states(getTriniumCasingState()).setExactLimit(6))
                .where('G', states(getGlassState()))
                .where('V', states(getVentCasingState(false), getVentCasingState(true)).setExactLimit(6))

                .where('W', abilities(MTEVoidFilterBlock.VOID_FILTER_ABILITY).setExactLimit(6))
                .where('R', abilities(MTEVoidRiftScanner.VOID_RIFT_SCANNER_ABILITY).setExactLimit(1))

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

    private static IBlockState getCollectorCasingState() {
        return VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getState(
                VTBlockLargeMultiblockCasing.CasingType.TRITANIUM_CASING);
    }

    protected void replaceVariantBlocksActive(boolean active) {
        World world = getWorld();
        if (world == null || world.isRemote || !isStructureFormed()) return;

        IBlockState fromState = getVentCasingState(!active);
        IBlockState toState = getVentCasingState(active);

        BlockPos controllerPos = getPos();
        // Радиус чуть больше структуры
        for (BlockPos checkPos : BlockPos.getAllInBoxMutable(
                controllerPos.add(-6, -1, -6),
                controllerPos.add(6, 9, 6))) {

            if (world.getBlockState(checkPos).equals(fromState)) {
                world.setBlockState(checkPos, toState, 2); // флаг 2 = не вызывать обновление соседей
            }
        }
    }

    private void setCollectorActive(boolean active) {
        if (this.isActive != active) {
            this.isActive = active;
            setVentsActive(active);
            markDirty();

            if (getWorld() != null && !getWorld().isRemote) {
                // Синхронизация активности с клиентом
                writeCustomData(GregtechDataCodes.WORKABLE_ACTIVE, buf -> buf.writeBoolean(active));
                // Принудительное обновление рендера
                scheduleRenderUpdate();
            }
        }
    }

    private static IBlockState getVentCasingState(boolean active) {
        return VTMetaBlocks.ACTIVE_BLOCK_CASING.getState(
                active ? VTActiveBlockCasing.CasingType.VENT_CASING_ACTIVE
                        : VTActiveBlockCasing.CasingType.VENT_CASING);
    }

    private static IBlockState getGlassState() {
        return MetaBlocks.TRANSPARENT_CASING.getState(BlockGlassCasing.CasingType.LAMINATED_GLASS);
    }

    @Override
    public boolean isActive() {
        return super.isActive() && this.isActive;
    }

    @Override
    public <T> T getCapability(Capability<T> capability, EnumFacing side) {
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
            return CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(outputBuffer);
        }
        return super.getCapability(capability, side);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);
        data.setTag("OutputBuffer", outputBuffer.serializeNBT());
        data.setInteger("ProgressTicks", progressTicks);
        data.setBoolean("IsActive", isActive);
        data.setBoolean("WorkingEnabled", workingEnabled);
        return data;
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        if (data.hasKey("OutputBuffer")) outputBuffer.deserializeNBT(data.getCompoundTag("OutputBuffer"));
        if (data.hasKey("ProgressTicks")) progressTicks = data.getInteger("ProgressTicks");
        if (data.hasKey("IsActive")) isActive = data.getBoolean("IsActive");
        if (data.hasKey("WorkingEnabled")) workingEnabled = data.getBoolean("WorkingEnabled");
    }

    @Override
    public List getMatchingShapes() {
        ArrayList shapes = new ArrayList<>();
        IBlockState triniumFrame = MetaBlocks.FRAMES.get(Materials.Trinium).getBlock(Materials.Trinium);
        shapes.add(MultiblockShapeInfo.builder()
                // Z = 0
                .aisle("CCCCCCC", "CCCCCCC", "CCCCCCC", "#######", "#######", "#######", "#######", "#######")
                // Z = 1
                .aisle("CCCCCCC", "C#####C", "C#####C", "#CGGGC#", "#CGVGC#", "#CGGGC#", "#CCCCC#", "#######")
                // Z = 2
                .aisle("CCCCCCC", "W#####W", "C#####C", "#G###G#", "#GV#VG#", "#G###G#", "#C###C#", "##CCC##")
                // Z = 3 (центр пола Y=0 — блок-сканер разлома R)
                .aisle("CCCRCCC", "W##T##W", "C##T##C", "#G#T#G#", "#G#T#G#", "#G#T#G#", "#C#T#C#", "##CCC##")

                // Z = 4
                .aisle("CCCCCCC", "W#####W", "C#####C", "#G###G#", "#GV#VG#", "#G###G#", "#C###C#", "##CCC##")
                // Z = 5
                .aisle("CCCCCCC", "C#####C", "C#####C", "#CGGGC#", "#CGVGC#", "#CGGGC#", "#CCCCC#", "#######")
                // Z = 6
                .aisle("CCESMCC", "CCCCCCC", "CCCCCCC", "#######", "#######", "#######", "#######", "#######")

                .where('S', VTMetaTileEntities.VOID_DUST_COLLECTOR, EnumFacing.SOUTH)
                .where('C', getCollectorCasingState())
                .where('F', triniumFrame)
                .where('G', getGlassState())
                .where('V', getVentCasingState(false))
                .where('W', VTMetaTileEntities.VOID_FILTER_BLOCK, EnumFacing.WEST)
                .where('E', MetaTileEntities.ENERGY_INPUT_HATCH[GTValues.UV], EnumFacing.SOUTH)
                .where('M', MetaTileEntities.MAINTENANCE_HATCH, EnumFacing.SOUTH)
                .where('#', Blocks.AIR.getDefaultState())
                .where('T', getTriniumCasingState())
                .where('R', VTMetaTileEntities.VOID_RIFT_SCANNER, EnumFacing.DOWN)
                .build());
        return shapes;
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
    public void receiveInitialSyncData(net.minecraft.network.PacketBuffer buf) {
        super.receiveInitialSyncData(buf);
        this.isActive = buf.readBoolean();
    }

    @Override
    public void writeInitialSyncData(net.minecraft.network.PacketBuffer buf) {
        super.writeInitialSyncData(buf);
        buf.writeBoolean(this.isActive);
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
        if (!canFitOutput()) {
            textList.add(new TextComponentString(
                    TextFormatting.YELLOW + I18n.format("gtvoidtech.gui.void_collector.buffer_full")));
        }
    }
}
