package ricky.ceu.gtvoidtech.api.metatileentity.multiblock;

import gregtech.api.metatileentity.multiblock.MultiblockAbility;

import ricky.ceu.gtvoidtech.api.capability.IQubitContainer;

/**
 * Капабилити мультиблоков, добавленные модом.
 * <p>
 * Имя капабилити GT не сохраняет в мире (экземпляры сравниваются по ссылке), оно нужно только
 * для логов, отладочного вывода и сообщений о неверной структуре — поэтому имя должно быть
 * осмысленным и совпадать по стилю с остальными именами GT.
 */
public final class VTMultiblockAbility {

    /** Люк, принимающий кубиты в контроллер (например, Circuit Assembly Line). */
    public static final MultiblockAbility<IQubitContainer> INPUT_QUBIT = new MultiblockAbility<>("input_qubit");
    /** Люк, отдающий кубиты из контроллера (Quantum Computer). */
    public static final MultiblockAbility<IQubitContainer> OUTPUT_QUBIT = new MultiblockAbility<>("output_qubit");

    private VTMultiblockAbility() {}
}
