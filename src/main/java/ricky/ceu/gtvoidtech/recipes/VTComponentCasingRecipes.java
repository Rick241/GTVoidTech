package ricky.ceu.gtvoidtech.recipes;

import gregtech.api.items.metaitem.MetaItem;
import gregtech.api.unification.ore.OrePrefix;
import gregtech.common.items.MetaItems;

import static gregtech.api.GTValues.LV;
import static gregtech.api.GTValues.VA;
import static gregtech.api.recipes.RecipeMaps.ASSEMBLER_RECIPES;
import static gregtech.api.unification.material.Materials.Steel;
import static gregtech.api.unification.ore.OrePrefix.*;
import static ricky.ceu.gtvoidtech.recipes.VTRecipeHelper.*;

public final class VTComponentCasingRecipes {

    private VTComponentCasingRecipes() {}

    public static void init() {
        // For ASSEMBLER Recipes LV=1 ... MAX=14. Default=8
        for (int tier = LV; tier <= 14; tier++) {
            motor(tier);
            piston(tier);
            pump(tier);
            conveyor(tier);
            robotArm(tier);
            emitter(tier);
            sensor(tier);
            fieldGen(tier);
        }
    }

    private static void motor(int tier) {
        ASSEMBLER_RECIPES.recipeBuilder()
                .circuitMeta(tier)
                .input(frameGt, getFrameMetallMaterial(tier))
                .input(plate, getPlate(tier), 4)
                .input(ring, getRingMetallMaterial(tier), 2)
                .inputs(getMotor(tier).getStackForm())
                .input(cableGtSingle, (getCableMaterial(tier)))
                .outputs(getMotorCasing(tier))
                .EUt(VA[LV])
                .duration(50)
                .buildAndRegister();
    }

    private static void piston(int tier) {
        ASSEMBLER_RECIPES.recipeBuilder()
                .circuitMeta(tier)
                .input(frameGt, Steel)
                .input(plate, Steel, 4)
                .input(ring, Steel, 2)
                .inputs(getPiston(tier).getStackForm())
                .outputs(getPistonCasing(tier))
                .EUt(VA[LV])
                .duration(50)
                .buildAndRegister();
    }

    private static void pump(int tier) {
        ASSEMBLER_RECIPES.recipeBuilder()
                .circuitMeta(tier)
                .input(frameGt, Steel)
                .input(plate, Steel, 4)
                .input(ring, Steel, 2)
                .inputs(getPump(tier).getStackForm())
                .outputs(getPumpCasing(tier))
                .EUt(VA[LV])
                .duration(50)
                .buildAndRegister();
    }

    private static void conveyor(int tier) {
        ASSEMBLER_RECIPES.recipeBuilder()
                .circuitMeta(tier)
                .input(frameGt, Steel)
                .input(plate, Steel, 4)
                .input(ring, Steel, 2)
                .inputs(getConveyor(tier).getStackForm())
                .outputs(getConveyorCasing(tier))
                .EUt(VA[LV])
                .duration(50)
                .buildAndRegister();
    }

    private static void robotArm(int tier) {
        ASSEMBLER_RECIPES.recipeBuilder()
                .circuitMeta(tier)
                .input(frameGt, Steel)
                .input(plate, Steel, 4)
                .input(ring, Steel, 2)
                .inputs(getRobotArm(tier).getStackForm())
                .outputs(getRobotArmCasing(tier))
                .EUt(VA[LV])
                .duration(50)
                .buildAndRegister();
    }

    private static void emitter(int tier) {
        ASSEMBLER_RECIPES.recipeBuilder()
                .circuitMeta(tier)
                .input(frameGt, Steel)
                .input(plate, Steel, 4)
                .input(ring, Steel, 2)
                .inputs(getEmitter(tier).getStackForm())
                .outputs(getEmitterCasing(tier))
                .EUt(VA[LV])
                .duration(50)
                .buildAndRegister();
    }

    private static void sensor(int tier) {
        ASSEMBLER_RECIPES.recipeBuilder()
                .circuitMeta(tier)
                .input(frameGt, Steel)
                .input(plate, Steel, 4)
                .input(ring, Steel, 2)
                .inputs(getSensor(tier).getStackForm())
                .outputs(getSensorCasing(tier))
                .EUt(VA[LV])
                .duration(50)
                .buildAndRegister();
    }

    private static void fieldGen(int tier) {
        ASSEMBLER_RECIPES.recipeBuilder()
                .circuitMeta(tier)
                .input(frameGt, Steel)
                .input(plate, Steel, 4)
                .input(ring, Steel, 2)
                .inputs(getFieldGenerator(tier).getStackForm())
                .outputs(getFieldGenCasing(tier))
                .EUt(VA[LV])
                .duration(50)
                .buildAndRegister();
    }
}
