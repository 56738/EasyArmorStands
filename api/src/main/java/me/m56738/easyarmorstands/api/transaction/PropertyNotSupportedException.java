package me.m56738.easyarmorstands.api.transaction;

import net.kyori.adventure.text.Component;

/**
 * Thrown when a property should be changed, but the element does not have it.
 */
public class PropertyNotSupportedException extends ChangeException {
    public PropertyNotSupportedException() {
        super(Component.translatable("easyarmorstands.error.property-not-supported"));
    }
}
