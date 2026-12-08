package ricky.ceu.gtvoidtech.common.metatileentities.machines;

import java.util.ArrayList;
import java.util.List;

import gregtech.api.pattern.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.GTValues;
import gregtech.api.capability.IOpticalComputationHatch;
import gregtech.api.capability.IOpticalComputationProvider;
import gregtech.api.capability.IOpticalComputationReceiver;
import gregtech.api.capability.impl.ComputationRecipeLogic;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.metatileentity.multiblock.RecipeMapMultiblockController;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;
import gregtech.common.blocks.BlockGlassCasing;
import gregtech.common.blocks.BlockWireCoil;
import gregtech.common.blocks.MetaBlocks;
import gregtech.common.metatileentities.MetaTileEntities;

import gregicality.multiblocks.common.block.GCYMMetaBlocks;
import gregicality.multiblocks.common.block.blocks.BlockUniqueCasing;

import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.api.render.VTTextures;
import ricky.ceu.gtvoidtech.api.util.GTVoidTechTraceabilityPredicate;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;
import ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities;

public class VTMassSpectrometer extends RecipeMapMultiblockController
        implements IOpticalComputationReceiver {

    private IOpticalComputationProvider computationProvider;

    public VTMassSpectrometer(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId, VTRecipeMaps.MASS_SPECTROMETER_RECIPES);
        this.recipeMapWorkable = new ComputationRecipeLogic(this, ComputationRecipeLogic.ComputationType.STEADY);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new VTMassSpectrometer(metaTileEntityId);
    }

    @Override
    protected void formStructure(PatternMatchContext context) {
        super.formStructure(context);
        List<IOpticalComputationHatch> providers = getAbilities(MultiblockAbility.COMPUTATION_DATA_RECEPTION);
        if (!providers.isEmpty()) {
            this.computationProvider = providers.get(0);
        }
    }

    @Override
    public void invalidateStructure() {
        super.invalidateStructure();
        this.computationProvider = null;
    }

    @Override
    public IOpticalComputationProvider getComputationProvider() {
        return this.computationProvider;
    }

    // J-образный магнитно-секторный масс-спектрометр (10 x 5 x 5):
    // C = SPECTROMETER_CASING (основной вакуумный корпус)
    // M = MAGNETIC_SECTOR_CASING (секторный электромагнит, отклоняющий ионы на 90°)
    // W = Катушка Триния (ионный ускоритель внутри вакуумной трубы)
    // P = PLASMA_INJECTOR (блок ICP-ионизации образца в плазме аргона)
    // G = FUSION_GLASS (смотровой вакуумный канал)
    // V = HEAT_VENT (охлаждение криомагнитов)
    @Override
    protected @NotNull BlockPattern createStructurePattern() {
        return FactoryBlockPattern.start()
                // Z = 0 (верхняя дуга J — магнитный секторный анализатор)
                .aisle("    CCCCC ", "    MMMMM ", "    CCCCC ", "          ", "          ")
                // Z = 1 (поворот вакуумного канала под 90°)
                .aisle("    CCCCC ", "    GWWWG ", "    MMMMM ", "    CCCCC ", "          ")
                // Z = 2 (основная разгонная труба + внутренняя полость ### + детектор справа)
                .aisle("CCCCCCCCCC", "CPGGW###GC", "CPGGW###GC", "CCCCCCCCCC", "       VC ")
                // Z = 3 (передний ряд вакуумной трубы и входной узел слева)
                .aisle("CCCCCCCCCC", "CPGGGGGGGC", "CPGGGGGGGC", "CCCCCCCCCC", "       VC ")
                // Z = 4 (лицевая панель: слева ионизатор, справа терминал детектора с контроллером S)
                .aisle("CCC    CSC", "CCC    CCC", "CCC    CCC", "CCC    CCC", "          ")
                .where('S', selfPredicate())
                .where('C', states(getSpectrometerCasingState())
                        .setMinGlobalLimited(65)
                        .or(abilities(MultiblockAbility.IMPORT_ITEMS).setMinGlobalLimited(1).setMaxGlobalLimited(2))
                        .or(abilities(MultiblockAbility.EXPORT_ITEMS).setMinGlobalLimited(1).setMaxGlobalLimited(2))
                        .or(abilities(MultiblockAbility.IMPORT_FLUIDS).setMinGlobalLimited(1).setMaxGlobalLimited(2))
                        .or(abilities(MultiblockAbility.INPUT_ENERGY).setMinGlobalLimited(1).setMaxGlobalLimited(2))
                        .or(abilities(MultiblockAbility.MAINTENANCE_HATCH).setExactLimit(1))
                        .or(abilities(MultiblockAbility.COMPUTATION_DATA_RECEPTION).setExactLimit(1)))
                .where('M', states(getMagneticSectorCasingState()))
                .where('P', states(getSpectrometerCasingState()))
                .where('W', states(getCoilState()))
                .where('G', states(getGlassState()))
                .where('V', states(getVentState()))
                .where('#', air())
                .where(' ', any())
                .build();
    }

    @Override
    public List<MultiblockShapeInfo> getMatchingShapes() {
        List<MultiblockShapeInfo> shapes = new ArrayList<>();
        MultiblockShapeInfo shapeInfo = MultiblockShapeInfo.builder()
                .aisle("    CCCCC ", "    MMMMM ", "    CCCCC ", "          ", "          ")
                .aisle("    CCCCC ", "    GWWWG ", "    MMMMM ", "    CCCCC ", "          ")
                .aisle("CCCCCCCCCC", "CPGGW###GC", "CPGGW###GC", "CCCCCCCCCC", "       VC ")
                .aisle("CCCCCCCCCC", "CPGGGGGGGC", "CPGGGGGGGC", "CCCCCCCCCC", "       VC ")
                .aisle("IFK    ESO", "CCC    DCO", "CCC    CCC", "CCC    CCC", "          ")
                .where('S', VTMetaTileEntities.MASS_SPECTROMETER, EnumFacing.SOUTH)
                .where('C', getSpectrometerCasingState())
                .where('M', getMagneticSectorCasingState())
                .where('P', getSpectrometerCasingState())
                .where('W', getCoilState())
                .where('G', getGlassState())
                .where('V', getVentState())
                .where('I', MetaTileEntities.ITEM_IMPORT_BUS[GTValues.UV], EnumFacing.SOUTH)
                .where('F', MetaTileEntities.FLUID_IMPORT_HATCH[GTValues.UV], EnumFacing.SOUTH)
                .where('K', MetaTileEntities.MAINTENANCE_HATCH, EnumFacing.SOUTH)
                .where('E', MetaTileEntities.ENERGY_INPUT_HATCH[GTValues.UV], EnumFacing.SOUTH)
                .where('O', MetaTileEntities.ITEM_EXPORT_BUS[GTValues.UV], EnumFacing.SOUTH)
                .where('D', MetaTileEntities.OPTICAL_DATA_HATCH_RECEIVER, EnumFacing.SOUTH)
                .where('#', net.minecraft.init.Blocks.AIR.getDefaultState())
                .build();
        shapes.add(shapeInfo);
        return shapes;
    }

    private static IBlockState getSpectrometerCasingState() {
        return VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getState(
                VTBlockLargeMultiblockCasing.CasingType.SPECTROMETER_CASING);
    }

    private static IBlockState getMagneticSectorCasingState() {
        return VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getState(
                VTBlockLargeMultiblockCasing.CasingType.MAGNETIC_SECTOR_CASING);
    }

    private static IBlockState getCoilState() {
        return MetaBlocks.WIRE_COIL.getState(BlockWireCoil.CoilType.TRINIUM);
    }

    private static IBlockState getGlassState() {
        return MetaBlocks.TRANSPARENT_CASING.getState(BlockGlassCasing.CasingType.FUSION_GLASS);
    }

    private static IBlockState getVentState() {
        return GCYMMetaBlocks.UNIQUE_CASING.getState(BlockUniqueCasing.UniqueCasingType.HEAT_VENT);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart sourcePart) {
        return VTTextures.SPECTROMETER_CASING;
    }

    @SideOnly(Side.CLIENT)
    @NotNull
    @Override
    protected ICubeRenderer getFrontOverlay() {
        return Textures.DATA_BANK_OVERLAY;
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, @NotNull List<String> tooltip, boolean advanced) {
        super.addInformation(stack, world, tooltip, advanced);
        tooltip.add(I18n.format("gtvoidtech.machine.mass_spectrometer.tooltip.1"));
        tooltip.add(I18n.format("gtvoidtech.machine.mass_spectrometer.tooltip.2"));
        tooltip.add(I18n.format("gtvoidtech.machine.mass_spectrometer.tooltip.3"));
    }
    @Override
    protected void addDisplayText(List<ITextComponent> textList) {
        super.addDisplayText(textList);
        if (!isStructureFormed()) return;

        int availableCWUt = computationProvider != null ? computationProvider.getMaxCWUt() : 0;
        int currentCWUt = 0;
        if (this.recipeMapWorkable instanceof ComputationRecipeLogic) {
            currentCWUt = ((ComputationRecipeLogic) this.recipeMapWorkable).getCurrentDrawnCWUt();
        }

        // Текущее потребление / доступная мощность вычислительной сети (CWU/t)
        textList.add(new TextComponentTranslation(
                "gtvoidtech.gui.mass_spectrometer.cwut",
                TextFormatting.AQUA.toString() + currentCWUt + TextFormatting.GRAY,
                TextFormatting.GREEN.toString() + availableCWUt));

        // Подсказка, если вычислительной мощности в сети не хватает для активного рецепта
        if (this.recipeMapWorkable.isWorkingEnabled() && !this.recipeMapWorkable.isActive() && availableCWUt == 0) {
            textList.add(new TextComponentTranslation("gtvoidtech.gui.mass_spectrometer.no_computation")
                    .setStyle(new net.minecraft.util.text.Style().setColor(TextFormatting.RED)));
        }
    }
}
