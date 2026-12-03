package ricky.ceu.gtvoidtech.mixin;

import org.spongepowered.asm.mixin.Mixin;

import appeng.container.implementations.ContainerInterfaceTerminal;

/**
 * Placeholder mixin for future Interface Terminal integration.
 * Currently does nothing — kept so the mixins.json entry resolves.
 * Can be extended later to show GT Pattern Hatches in the AE2 terminal list.
 */
@Mixin(value = ContainerInterfaceTerminal.class, remap = false)
public abstract class MixinContainerInterfaceTerminal {
    // Intentionally empty for now.
}
