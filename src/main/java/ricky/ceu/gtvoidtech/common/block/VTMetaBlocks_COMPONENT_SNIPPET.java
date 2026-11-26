/*
 * Добавь в VTMetaBlocks:
 *
 * public static VTBlockMotorCasing MOTOR_CASING;
 * public static VTBlockConveyorCasing CONVEYOR_CASING;
 * ... аналогично PUMP, PISTON, ROBOT_ARM, EMITTER, SENSOR, FIELD_GEN
 *
 * В init():
 * MOTOR_CASING = new VTBlockMotorCasing();
 * MOTOR_CASING.setRegistryName("motor_casing");
 * // + ItemBlock registration как у LARGE_MULTIBLOCK_CASING
 */
package ricky.ceu.gtvoidtech.common.block;

/** Documentation-only snippet — merge into VTMetaBlocks manually. */
public final class VTMetaBlocks_COMPONENT_SNIPPET {
    private VTMetaBlocks_COMPONENT_SNIPPET() {}
}
