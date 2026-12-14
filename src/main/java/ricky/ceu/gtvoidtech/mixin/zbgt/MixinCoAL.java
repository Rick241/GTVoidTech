package ricky.ceu.gtvoidtech.mixin.zbgt;

import static com.zorbatron.zbgt.api.pattern.TraceabilityPredicates.*;
import static gregtech.api.unification.material.Materials.TungstenSteel;
import static gregtech.api.util.RelativeDirection.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import com.zorbatron.zbgt.api.metatileentity.LaserCapableRecipeMapMultiblockController;
import com.zorbatron.zbgt.common.metatileentities.multi.electric.MTECoAL;

import gregtech.api.capability.IOpticalComputationReceiver;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.pattern.PatternMatchContext;
import gregtech.api.recipes.RecipeMap;
import gregtech.common.blocks.*;

import ricky.ceu.gtvoidtech.api.util.GTVoidTechTraceabilityPredicate;
import ricky.ceu.gtvoidtech.api.util.VTComponentType;

@Mixin(value = MTECoAL.class, remap = false)
public abstract class MixinCoAL extends LaserCapableRecipeMapMultiblockController
                                implements IOpticalComputationReceiver {

    @Unique
    private Map<VTComponentType, Integer> vt$components = Collections.emptyMap();

    public MixinCoAL(ResourceLocation metaTileEntityId, RecipeMap<?> recipeMap) {
        super(metaTileEntityId, recipeMap);
    }

    @Shadow
    protected abstract IBlockState getCasingState();

    @Shadow
    protected abstract IBlockState getPipeCasingState();

    @Shadow
    protected abstract IBlockState getGlassState();

    @Shadow
    protected abstract IBlockState getFilterState();

    @Shadow
    protected abstract IBlockState getAssemblyState();

    @Shadow
    protected abstract IBlockState getAssemblyControlState();

    /**
     * @author GTVoidTech
     * @reason Базовый шаблон структуры MTECoAL из ZBGT для последующей кастомизации
     */
    @Overwrite
    protected BlockPattern createStructurePattern() {
        return FactoryBlockPattern.start(RIGHT, UP, FRONT)
                .aisle("CCCCCCCCC", "C##F#F##C", "C##CCC##C", "C#######C", "C#######C", "C#######C", "CC#CCC#CC",
                        " CCCSCCC ", "   CCC   ", "         ")
                .aisle("CCCCCCCCC", "G#######G", "G##CCC##G", "G##YRY##G", "G#######G", "G#######G", "C#######C",
                        "T#######T", " TCCCCCT ", "         ")
                .aisle("CCCCCCCCC", "G#######G", "G##CCC##G", "G#AYRYA#G", "GB#####BG", "GB#####BG", "CB#####BC",
                        "T#######T", " TC###CT ", "   CIC   ")
                .aisle("CCCCCCCCC", "G#######G", "G##CCC##G", "G##YRY##G", "G#######G", "G#######G", "C#######C",
                        "T#######T", " TC###CT ", "   CIC   ")
                .aisle("CCCCCCCCC", "GP#####PG", "GP#CCC#PG", "GP#YRY#PG", "GP#####PG", "GP##B##PG", "CPP#A#PPC",
                        "T#PPAPP#T", " TC###CT ", "   III   ")
                .aisle("CCCCCCCCC", "G#######G", "G##CCC##G", "G##YRY##G", "G#######G", "G#######G", "C#######C",
                        "T#######T", " TC###CT ", "   CIC   ")
                .aisle("CCCCCCCCC", "G#######G", "G##CCC##G", "G#AYRYA#G", "GB#####BG", "GB#####BG", "CB#####BC",
                        "T#######T", " TC###CT ", "   CIC   ")
                .aisle("CCCCCCCCC", "G#######G", "G##CCC##G", "G##YRY##G", "G#######G", "G#######G", "C#######C",
                        "T#######T", " TC###CT ", "   CIC   ")
                .aisle("CCCCCCCCC", "CP#####PC", "CP#CCC#PC", "CP#YRY#PC", "CP#####PC", "CP##B##PC", "CPP#A#PPC",
                        "T#PPAPP#T", " TC###CT ", "   III   ")
                .aisle("CCCCCCCCC", "G#######G", "G##CCC##G", "G##YRY##G", "G#######G", "G#######G", "C#######C",
                        "T#######T", " TC###CT ", "   CIC   ")
                .aisle("CCCCCCCCC", "G#######G", "G##CCC##G", "G#AYRYA#G", "GB#####BG", "GB#####BG", "CB#####BC",
                        "T#######T", " TC###CT ", "   CIC   ")
                .aisle("CCCCCCCCC", "G#######G", "G##CCC##G", "G##YRY##G", "G#######G", "G#######G", "C#######C",
                        "T#######T", " TC###CT ", "   CIC   ")
                .aisle("CCCCCCCCC", "GP#####PG", "GP#CCC#PG", "GP#YRY#PG", "GP#####PG", "GP##B##PG", "CPP#A#PPC",
                        "T#PPAPP#T", " TC###CT ", "   III   ")
                .aisle("CCCCCCCCC", "G#######G", "G##CCC##G", "G##YRY##G", "G#######G", "G#######G", "C#######C",
                        "T#######T", " TC###CT ", "   CIC   ")
                .aisle("CCCCCCCCC", "G#######G", "G##CCC##G", "G#AYRYA#G", "GB#####BG", "GB#####BG", "CB#####BC",
                        "T#######T", " TC###CT ", "   CIC   ")
                .aisle("CCCCCCCCC", "G#######G", "G##CCC##G", "G##YRY##G", "G#######G", "G#######G", "C#######C",
                        "T#######T", " TC###CT ", "   CIC   ")
                .aisle("CCCCCCCCC", "CP#####PC", "CP#CCC#PC", "CP#YRY#PC", "CP#####PC", "CP##B##PC", "CPP#A#PPC",
                        "T#PPAPP#T", " TC###CT ", "   III   ")
                .aisle("CCCCCCCCC", "G#######G", "G##CCC##G", "G##YRY##G", "G#######G", "G#######G", "C#######C",
                        "T#######T", " TC###CT ", "   CIC   ")
                .aisle("CCCCCCCCC", "G#######G", "G##CCC##G", "G#AYRYA#G", "GB#####BG", "GB#####BG", "CB#####BC",
                        "T#######T", " TC###CT ", "   CIC   ")
                .aisle("CCCCCCCCC", "G#######G", "G##CCC##G", "G##YRY##G", "G#######G", "G#######G", "C#######C",
                        "T#######T", " TC###CT ", "   CIC   ")
                .aisle("CCCCCCCCC", "GP#####PG", "GP#CCC#PG", "GP#YRY#PG", "GP#####PG", "GP##B##PG", "CPP#A#PPC",
                        "T#PPAPP#T", " TC###CT ", "   III   ")
                .aisle("CCCCCCCCC", "G#######G", "G##CCC##G", "G##YRY##G", "G#######G", "G#######G", "C#######C",
                        "T#######T", " TC###CT ", "   CIC   ")
                .aisle("CCCCCCCCC", "G#######G", "G##CCC##G", "G#AYRYA#G", "GB#####BG", "GB#####BG", "CB#####BC",
                        "T#######T", " TC###CT ", "   CIC   ")
                .aisle("CCCCCCCCC", "G#######G", "G##CCC##G", "G##YRY##G", "G#######G", "G#######G", "C#######C",
                        "T#######T", " TC###CT ", "   CIC   ")
                .aisle("CCCCCCCCC", "CP#####PC", "CP#CCC#PC", "CP#YRY#PC", "CP#####PC", "CP##B##PC", "CPP#A#PPC",
                        "T#PPAPP#T", " TC###CT ", "   III   ")
                .aisle("CCCCCCCCC", "G#######G", "G##CCC##G", "G##YRY##G", "G#######G", "G#######G", "C#######C",
                        "T#######T", " TC###CT ", "   CIC   ")
                .aisle("CCCCCCCCC", "G#######G", "G##CCC##G", "G#AYRYA#G", "GB#####BG", "GB#####BG", "CB#####BC",
                        "T#######T", " TC###CT ", "   CIC   ")
                .aisle("CCCCCCCCC", "G#######G", "G##CCC##G", "G##YRY##G", "G#######G", "G#######G", "C#######C",
                        "T#######T", " TC###CT ", "   CIC   ")
                .aisle("CCCCCCCCC", "GP#####PG", "GP#CCC#PG", "GP#YRY#PG", "GP#####PG", "GP##B##PG", "CPP#A#PPC",
                        "T#PPAPP#T", " TC###CT ", "   III   ")
                .aisle("CCCCCCCCC", "G##F#F##G", "G##CCC##G", "G##YRY##G", "G#######G", "G#######G", "C#######C",
                        "T#######T", " TC###CT ", "   CIC   ")
                .aisle("CCCCCCCCC", "G#######G", "G##CCC##G", "G#AYRYA#G", "GB#####BG", "GB#####BG", "CB#####BC",
                        "T#######T", " TC###CT ", "   CIC   ")
                .aisle("CCCCCCCCC", "G#######G", "G##CCC##G", "G##YRY##G", "G#######G", "G#######G", "C#######C",
                        "T#######T", " TCCCCCT ", "         ")
                .aisle("CCCCCCCCC", "C##CCC##C", "C#######C", "C#######C", "C#######C", "C#######C", "CC#####CC",
                        " CCCCCCC ", "         ", "         ")
                .where('S', selfPredicate())
                .where('R', GTVoidTechTraceabilityPredicate.conveyorCasings())
                .where('Y', GTVoidTechTraceabilityPredicate.robotArmCasings())
                .where('F', frames(TungstenSteel))
                .where('G', states(getGlassState()))
                .where('T', states(getFilterState()))
                .where('I', coALCasings())
                .where('A', states(getAssemblyState()))
                .where('B', states(getAssemblyControlState()))
                .where('P', states(getPipeCasingState()))
                .where('C', states(getCasingState()).setMinGlobalLimited(630)
                        .or(abilities(MultiblockAbility.COMPUTATION_DATA_RECEPTION).setExactLimit(1))
                        .or(autoAbilities(true, true, true, true, true, true, false)))
                .where('#', air())
                .where(' ', any())
                .build();
    }

    @Override
    protected void formStructure(PatternMatchContext context) {
        super.formStructure(context);
        this.vt$components = VTComponentType.readFromContext(context);
    }

    @Override
    public void invalidateStructure() {
        super.invalidateStructure();
        this.vt$components = Collections.emptyMap();
    }

    @Override
    protected void addDisplayText(List<ITextComponent> textList) {
        super.addDisplayText(textList);
        if (isStructureFormed()) {
            VTComponentType.appendDisplayText(textList, vt$components);
        }
    }
}
