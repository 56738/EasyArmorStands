package me.m56738.easyarmorstands.api.transaction;

import net.kyori.adventure.text.Component;

/**
 * Thrown when an element should be changed or destroyed, but does not exist or could not be found.
 */
public class ElementNotFoundException extends ChangeException {
    public ElementNotFoundException() {
        super(Component.translatable("easyarmorstands.error.entity-not-found"));
    }
}
