package me.m56738.easyarmorstands.api.transaction;

import net.kyori.adventure.text.Component;

/**
 * Thrown when an element should be spawned, but it already exists or its name is already used.
 */
public class ElementAlreadyExistsException extends ChangeException {
    public ElementAlreadyExistsException() {
        super(Component.translatable("easyarmorstands.error.entity-already-exists"));
    }
}
