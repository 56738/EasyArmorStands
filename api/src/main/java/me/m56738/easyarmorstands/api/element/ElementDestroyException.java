package me.m56738.easyarmorstands.api.element;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

/**
 * Thrown when an element could not be destroyed.
 * The reason is shown to the player who attempted it.
 */
public class ElementDestroyException extends Exception {
    private final Component reason;

    public ElementDestroyException(Component reason) {
        super(PlainTextComponentSerializer.plainText().serialize(reason), null, false, false);
        this.reason = reason;
    }

    public Component getReason() {
        return reason;
    }
}
