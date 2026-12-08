package ricky.ceu.gtvoidtech.common.metatileentities.machines;

import java.util.List;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

import org.jetbrains.annotations.NotNull;

import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.pattern.TraceabilityPredicate;
import gregtech.api.unification.material.Materials;
import gregtech.api.util.RelativeDirection;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;
import gregtech.common.blocks.BlockMetalCasing;
import gregtech.common.blocks.MetaBlocks;

import ricky.ceu.gtvoidtech.api.metatileentity.VTMultiblockController;
import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.api.util.GTVoidTechTraceabilityPredicate;

public class VTNeutronCollector extends VTMultiblockController {

    private boolean canSeeSky = false;
    private double heightSpeedMultiplier = 1.0;

    public VTNeutronCollector(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId, VTRecipeMaps.NEUTRON_COLLECTOR_RECIPES);
        this.recipeMapWorkable = new NeutronCollectorRecipeLogic(this);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new VTNeutronCollector(metaTileEntityId);
    }

    // =========================================================================
    // ПАТТЕРН СТРУКТУРЫ: Параболическая антенна (Диаметр 15, Высота 8, смотрит ВВЕРХ)
    // RelativeDirection.RIGHT, FRONT, UP -> каждый aisle() это горизонтальный слой снизу вверх!
    // =========================================================================
    @Override
    protected @NotNull BlockPattern createStructurePattern() {
        return FactoryBlockPattern.start(RelativeDirection.RIGHT, RelativeDirection.FRONT, RelativeDirection.UP)
                // Слой 0 (Y=0, низ): Опорная база (7x7 со скошенными углами) + Контроллер S на ПЕРЕДНЕЙ стенке (строка
                // 4)
                .aisle(
                        "               ",
                        "               ",
                        "               ",
                        "               ",
                        "     IISII     ",
                        "    IIIIIII    ",
                        "    IIIIIII    ",
                        "    IIIIIII    ",
                        "    IIIIIII    ",
                        "    IIIIIII    ",
                        "     IIIII     ",
                        "               ",
                        "               ",
                        "               ",
                        "               ")
                // Слой 1 (Y=1): Дно чаши (Диаметр 9)
                .aisle(
                        "               ",
                        "               ",
                        "               ",
                        "     CCCCC     ",
                        "    CCCCCCC    ",
                        "   CCCCCCCCC   ",
                        "   CCCCCCCCC   ",
                        "   CCCCCCCCC   ",
                        "   CCCCCCCCC   ",
                        "   CCCCCCCCC   ",
                        "    CCCCCCC    ",
                        "     CCCCC     ",
                        "               ",
                        "               ",
                        "               ")
                // Слой 2 (Y=2): Расширение чаши (Диаметр 11) + мачта F в центре
                .aisle(
                        "               ",
                        "               ",
                        "     CCCCC     ",
                        "   CCCCCCCCC   ",
                        "  CCC     CCC  ",
                        "  CC       CC  ",
                        "  CC       CC  ",
                        "  CC   F   CC  ",
                        "  CC       CC  ",
                        "  CC       CC  ",
                        "  CCC     CCC  ",
                        "   CCCCCCCCC   ",
                        "     CCCCC     ",
                        "               ",
                        "               ")
                // Слой 3 (Y=3): Средняя секция чаши (Диаметр 13) + мачта F в центре
                .aisle(
                        "               ",
                        "     CCCCC     ",
                        "   CCCCCCCCC   ",
                        "  CCC     CCC  ",
                        " CC         CC ",
                        " C           C ",
                        " C           C ",
                        " C     F     C ",
                        " C           C ",
                        " C           C ",
                        " CC         CC ",
                        "  CCC     CCC  ",
                        "   CCCCCCCCC   ",
                        "     CCCCC     ",
                        "               ")
                // Слой 4 (Y=4): Широкий обод чаши (Диаметр 15) + верх мачты F
                .aisle(
                        "     CCCCC     ",
                        "   CCCCCCCCC   ",
                        "  CC       CC  ",
                        " C           C ",
                        "C             C",
                        "C             C",
                        "C             C",
                        "C      F      C",
                        "C             C",
                        "C             C",
                        "C             C",
                        " C           C ",
                        "  CC       CC  ",
                        "   CCCCCCCCC   ",
                        "     CCCCC     ")
                // Слой 5 (Y=5, верх): Финальный кант антенны (Диаметр 15) и Sensor Casing (E) на вершине шпиля
                .aisle(
                        "     CCCCC     ",
                        "   CC     CC   ",
                        "  C         C  ",
                        " C           C ",
                        "C             C",
                        "C             C",
                        "C             C",
                        "C      E      C",
                        "C             C",
                        "C             C",
                        "C             C",
                        " C           C ",
                        "  C         C  ",
                        "   CC     CC   ",
                        "     CCCCC     ")
                .where('S', selfPredicate())
                .where('C', states(getCasingState()).setMinGlobalLimited(110))
                .where('E', GTVoidTechTraceabilityPredicate.sensorCasings())
                .where('F', getFramePredicate())
                .where('I',
                        states(getCasingState()).setMinGlobalLimited(110)
                                .or(autoAbilities(true, true, true, true, true, true, false)))
                .where(' ', any())
                .build();
    }

    protected IBlockState getCasingState() {
        return MetaBlocks.METAL_CASING.getState(BlockMetalCasing.MetalCasingType.STEEL_SOLID);
    }

    protected TraceabilityPredicate getFramePredicate() {
        return frames(Materials.Neutronium);
    }

    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart sourcePart) {
        return Textures.SOLID_STEEL_CASING;
    }

    // =========================================================================
    // ПРОВЕРКА ОТКРЫТОГО НЕБА И РАСЧЁТ УСКОРЕНИЯ ОТ ВЫСОТЫ (Y)
    // =========================================================================
    @Override
    protected void updateFormedValid() {
        super.updateFormedValid();
        World world = getWorld();
        if (!world.isRemote && getOffsetTimer() % 20 == 0) {
            // Центр чаши на 3 блока глубже контроллера S (т.к. S на 10-й строке из 15, центр на 7-й -> сдвиг на 3 блока
            // назад)
            BlockPos topReceiverAir = getPos().offset(getFrontFacing().getOpposite(), 3).up(8);
            this.canSeeSky = world.canSeeSky(topReceiverAir);
            int y = getPos().getY();
            if (y <= 60) {
                this.heightSpeedMultiplier = 1.0;
            } else {
                this.heightSpeedMultiplier = 1.0 + ((Math.min(y, 256) - 60) / 196.0) * 2.0;
            }
        }
    }

    @Override
    public double getDurationMultiplier() {
        double baseMult = super.getDurationMultiplier();
        return baseMult / Math.max(1.0, heightSpeedMultiplier);
    }

    @Override
    protected void addDisplayText(List textList) {
        super.addDisplayText(textList);
        if (!isStructureFormed()) return;
        if (!canSeeSky) {
            textList.add(new TextComponentString(TextFormatting.RED + "Приёмник перекрыт: нет доступа к небу!"));
        } else {
            textList.add(new TextComponentString(TextFormatting.GREEN + "Поток частиц: СТАБИЛЕН"));
            textList.add(new TextComponentString(TextFormatting.AQUA +
                    String.format("Высота (Y=%d): скорость %.2fx", getPos().getY(), heightSpeedMultiplier)));
        }
    }

    private static class NeutronCollectorRecipeLogic extends VTMultiblockRecipeLogic {

        public NeutronCollectorRecipeLogic(VTNeutronCollector controller) {
            super(controller);
        }
    }
}
