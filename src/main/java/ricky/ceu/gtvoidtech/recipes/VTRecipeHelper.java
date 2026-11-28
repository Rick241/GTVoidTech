package ricky.ceu.gtvoidtech.recipes;

import com.cleanroommc.groovyscript.compat.vanilla.OreDict;
import net.minecraft.item.ItemStack;

import gregtech.api.items.metaitem.MetaItem;
import gregtech.api.unification.material.MarkerMaterials;
import gregtech.api.unification.material.Material;
import gregtech.api.unification.material.Materials;
import gregtech.common.metatileentities.MetaTileEntities;

import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;

import static gregtech.api.GTValues.*;
import static gregtech.api.unification.material.Materials.Iron;
import static gregtech.api.unification.material.Materials.Steel;
import static gregtech.api.unification.ore.OrePrefix.frameGt;
import static gregtech.common.items.MetaItems.*;

/**
 * Хелперы для рецептов: компоненты, схемы, материалы и component casings по тиру.
 */
public final class VTRecipeHelper {

    private VTRecipeHelper() {}

    // ======================== Circuits ========================

    public static Material getCircuitByTier(int tier) {
        return switch (tier) {
            case LV -> MarkerMaterials.Tier.LV;
            case MV -> MarkerMaterials.Tier.MV;
            case HV -> MarkerMaterials.Tier.HV;
            case EV -> MarkerMaterials.Tier.EV;
            case IV -> MarkerMaterials.Tier.IV;
            case LuV -> MarkerMaterials.Tier.LuV;
            case ZPM -> MarkerMaterials.Tier.ZPM;
            case UV -> MarkerMaterials.Tier.UV;
            case UHV -> MarkerMaterials.Tier.UHV;
            case UEV -> MarkerMaterials.Tier.UEV;
            case UIV -> MarkerMaterials.Tier.UIV;
            case UXV -> MarkerMaterials.Tier.UXV;
            case OpV -> MarkerMaterials.Tier.OpV;
            case MAX -> MarkerMaterials.Tier.MAX;
            default -> MarkerMaterials.Tier.ULV;
        };
    }

    // ======================== Components ========================

    public static MetaItem<?>.MetaValueItem getMotor(int tier) {
        return switch (tier) {
            case MV -> ELECTRIC_MOTOR_MV;
            case HV -> ELECTRIC_MOTOR_HV;
            case EV -> ELECTRIC_MOTOR_EV;
            case IV -> ELECTRIC_MOTOR_IV;
            case LuV -> ELECTRIC_MOTOR_LuV;
            case ZPM -> ELECTRIC_MOTOR_ZPM;
            case UV -> ELECTRIC_MOTOR_UV;
            case UHV -> ELECTRIC_MOTOR_UHV;
            case UEV -> ELECTRIC_MOTOR_UEV;
            case UIV -> ELECTRIC_MOTOR_UIV;
            case UXV -> ELECTRIC_MOTOR_UXV;
            case OpV -> ELECTRIC_MOTOR_OpV;
            default -> ELECTRIC_MOTOR_LV;
        };
    }

    public static MetaItem<?>.MetaValueItem getPiston(int tier) {
        return switch (tier) {
            case MV -> ELECTRIC_PISTON_MV;
            case HV -> ELECTRIC_PISTON_HV;
            case EV -> ELECTRIC_PISTON_EV;
            case IV -> ELECTRIC_PISTON_IV;
            case LuV -> ELECTRIC_PISTON_LUV;
            case ZPM -> ELECTRIC_PISTON_ZPM;
            case UV -> ELECTRIC_PISTON_UV;
            case UHV -> ELECTRIC_PISTON_UHV;
            case UEV -> ELECTRIC_PISTON_UEV;
            case UIV -> ELECTRIC_PISTON_UIV;
            case UXV -> ELECTRIC_PISTON_UXV;
            case OpV -> ELECTRIC_PISTON_OpV;
            default -> ELECTRIC_PISTON_LV;
        };
    }

    public static MetaItem<?>.MetaValueItem getPump(int tier) {
        return switch (tier) {
            case MV -> ELECTRIC_PUMP_MV;
            case HV -> ELECTRIC_PUMP_HV;
            case EV -> ELECTRIC_PUMP_EV;
            case IV -> ELECTRIC_PUMP_IV;
            case LuV -> ELECTRIC_PUMP_LuV;
            case ZPM -> ELECTRIC_PUMP_ZPM;
            case UV -> ELECTRIC_PUMP_UV;
            case UHV -> ELECTRIC_PUMP_UHV;
            case UEV -> ELECTRIC_PUMP_UEV;
            case UIV -> ELECTRIC_PUMP_UIV;
            case UXV -> ELECTRIC_PUMP_UXV;
            case OpV -> ELECTRIC_PUMP_OpV;
            default -> ELECTRIC_PUMP_LV;
        };
    }

    public static MetaItem<?>.MetaValueItem getConveyor(int tier) {
        return switch (tier) {
            case MV -> CONVEYOR_MODULE_MV;
            case HV -> CONVEYOR_MODULE_HV;
            case EV -> CONVEYOR_MODULE_EV;
            case IV -> CONVEYOR_MODULE_IV;
            case LuV -> CONVEYOR_MODULE_LuV;
            case ZPM -> CONVEYOR_MODULE_ZPM;
            case UV -> CONVEYOR_MODULE_UV;
            case UHV -> CONVEYOR_MODULE_UHV;
            case UEV -> CONVEYOR_MODULE_UEV;
            case UIV -> CONVEYOR_MODULE_UIV;
            case UXV -> CONVEYOR_MODULE_UXV;
            case OpV -> CONVEYOR_MODULE_OpV;
            default -> CONVEYOR_MODULE_LV;
        };
    }

    public static MetaItem<?>.MetaValueItem getRobotArm(int tier) {
        return switch (tier) {
            case MV -> ROBOT_ARM_MV;
            case HV -> ROBOT_ARM_HV;
            case EV -> ROBOT_ARM_EV;
            case IV -> ROBOT_ARM_IV;
            case LuV -> ROBOT_ARM_LuV;
            case ZPM -> ROBOT_ARM_ZPM;
            case UV -> ROBOT_ARM_UV;
            case UHV -> ROBOT_ARM_UHV;
            case UEV -> ROBOT_ARM_UEV;
            case UIV -> ROBOT_ARM_UIV;
            case UXV -> ROBOT_ARM_UXV;
            case OpV -> ROBOT_ARM_OpV;
            default -> ROBOT_ARM_LV;
        };
    }

    public static MetaItem<?>.MetaValueItem getEmitter(int tier) {
        return switch (tier) {
            case MV -> EMITTER_MV;
            case HV -> EMITTER_HV;
            case EV -> EMITTER_EV;
            case IV -> EMITTER_IV;
            case LuV -> EMITTER_LuV;
            case ZPM -> EMITTER_ZPM;
            case UV -> EMITTER_UV;
            case UHV -> EMITTER_UHV;
            case UEV -> EMITTER_UEV;
            case UIV -> EMITTER_UIV;
            case UXV -> EMITTER_UXV;
            case OpV -> EMITTER_OpV;
            default -> EMITTER_LV;
        };
    }

    public static MetaItem<?>.MetaValueItem getSensor(int tier) {
        return switch (tier) {
            case MV -> SENSOR_MV;
            case HV -> SENSOR_HV;
            case EV -> SENSOR_EV;
            case IV -> SENSOR_IV;
            case LuV -> SENSOR_LuV;
            case ZPM -> SENSOR_ZPM;
            case UV -> SENSOR_UV;
            case UHV -> SENSOR_UHV;
            case UEV -> SENSOR_UEV;
            case UIV -> SENSOR_UIV;
            case UXV -> SENSOR_UXV;
            case OpV -> SENSOR_OpV;
            default -> SENSOR_LV;
        };
    }

    public static MetaItem<?>.MetaValueItem getFieldGenerator(int tier) {
        return switch (tier) {
            case MV -> FIELD_GENERATOR_MV;
            case HV -> FIELD_GENERATOR_HV;
            case EV -> FIELD_GENERATOR_EV;
            case IV -> FIELD_GENERATOR_IV;
            case LuV -> FIELD_GENERATOR_LuV;
            case ZPM -> FIELD_GENERATOR_ZPM;
            case UV -> FIELD_GENERATOR_UV;
            case UHV -> FIELD_GENERATOR_UHV;
            case UEV -> FIELD_GENERATOR_UEV;
            case UIV -> FIELD_GENERATOR_UIV;
            case UXV -> FIELD_GENERATOR_UXV;
            case OpV -> FIELD_GENERATOR_OpV;
            default -> FIELD_GENERATOR_LV;
        };
    }

    // ======================== Hull / Cable / Materials ========================

    public static ItemStack getHull(int tier) {
        if (tier < ULV || tier >= MetaTileEntities.HULL.length) tier = LV;
        return MetaTileEntities.HULL[tier].getStackForm();
    }

    /** Кабель тира (для cableGtSingle) */
    public static Material getCable(int tier) {
        return switch (tier) {
            case MV -> Materials.Copper;
            case HV -> Materials.Gold;
            case EV -> Materials.Aluminium;
            case IV -> Materials.Tungsten;
            case LuV -> Materials.VanadiumGallium;
            case ZPM -> Materials.Naquadah;
            case UV -> Materials.NaquadahAlloy;
            default -> Materials.Tin;
        };
    }

    /** Пластина тира */
    public static Material getPlate(int tier) {
        return switch (tier) {
            case MV -> Materials.Aluminium;
            case HV -> Materials.StainlessSteel;
            case EV -> Materials.Titanium;
            case IV -> Materials.TungstenSteel;
            case LuV -> Materials.RhodiumPlatedPalladium;
            case ZPM -> Materials.NaquadahAlloy;
            case UV -> Materials.Darmstadtium;
            default -> Steel;
        };
    }
    public static Material getFrameMetallMaterial(int tier) {
        return switch (tier) {
            case LV -> Materials.Steel;
            case MV -> Materials.Bronze;
            case HV -> Materials.Electrum;
            case EV -> Materials.Titanium;
            case IV -> Materials.Tungsten;
            case LuV -> Materials.HSSG;
            case ZPM -> Materials.Osmiridium;
            case UV -> Materials.Tritanium;
            default -> Materials.Iron;
        };
    }

    public static Material getPlateMetallMaterial(int tier) {
        return switch (tier) {
            case LV -> Materials.Steel;
            case MV -> Materials.Bronze;
            case HV -> Materials.Electrum;
            case EV -> Materials.Titanium;
            case IV -> Materials.Tungsten;
            case LuV -> Materials.HSSG;
            case ZPM -> Materials.Osmiridium;
            case UV -> Materials.Tritanium;
            default -> Materials.Iron;
        };
    }

    public static Material getRingMetallMaterial(int tier) {
        return switch (tier) {
            case LV -> Materials.Steel;
            case MV -> Materials.Bronze;
            case HV -> Materials.Electrum;
            case EV -> Materials.Titanium;
            case IV -> Materials.Tungsten;
            case LuV -> Materials.HSSG;
            case ZPM -> Materials.Osmiridium;
            case UV -> Materials.Tritanium;
            default -> Materials.Iron;
        };
    }

    /** Болт / винт тира */
    public static Material getBolt(int tier) {
        return getPlate(tier);
    }

    /** Стержень тира */
    public static Material getRod(int tier) {
        return getPlate(tier);
    }

    /** Шестерня тира */
    public static Material getGear(int tier) {
        return getPlate(tier);
    }

    /** Кольцо тира */
    public static Material getRing(int tier) {
        return getPlate(tier);
    }

    /** Винт тира */
    public static Material getScrew(int tier) {
        return getPlate(tier);
    }

    // ======================== Component Casings ========================
    // meta = tier - 1 (LV=0, MV=1, HV=2, EV=3, IV=4)

    public static ItemStack getMotorCasing(int tier) {
        return casing(VTMetaBlocks.MOTOR_CASING, tier);
    }

    public static ItemStack getPistonCasing(int tier) {
        return casing(VTMetaBlocks.PISTON_CASING, tier);
    }

    public static ItemStack getPumpCasing(int tier) {
        return casing(VTMetaBlocks.PUMP_CASING, tier);
    }

    public static ItemStack getConveyorCasing(int tier) {
        return casing(VTMetaBlocks.CONVEYOR_CASING, tier);
    }

    public static ItemStack getRobotArmCasing(int tier) {
        return casing(VTMetaBlocks.ROBOT_ARM_CASING, tier);
    }

    public static ItemStack getEmitterCasing(int tier) {
        return casing(VTMetaBlocks.EMITTER_CASING, tier);
    }

    public static ItemStack getSensorCasing(int tier) {
        return casing(VTMetaBlocks.SENSOR_CASING, tier);
    }

    public static ItemStack getFieldGenCasing(int tier) {
        return casing(VTMetaBlocks.FIELD_GEN_CASING, tier);
    }

    private static ItemStack casing(net.minecraft.block.Block block, int tier) {
        if (block == null) return ItemStack.EMPTY;
        int meta = Math.max(0, Math.min(tier - 1, 15));
        return new ItemStack(block, 1, meta);
    }
}
