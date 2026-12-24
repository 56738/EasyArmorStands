package me.m56738.easyarmorstands.api.transaction;

import net.kyori.adventure.text.Component;

/**
 * Thrown when the player does not have permission to perform a change, or when an event was cancelled.
 */
public class ChangeDeniedException extends ChangeException {
    public ChangeDeniedException(Component reason) {
        super(reason);
    }
}
