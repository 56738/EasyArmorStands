package me.m56738.easyarmorstands.api.element;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

/**
 * Thrown when an element could not be spawned.
 * The reason is shown to the player who attempted it.
 */
public class ElementSpawnException extends Exception {
    private final Component reason;

    public ElementSpawnException(Component reason) {
        super(PlainTextComponentSerializer.plainText().serialize(reason), null, false, false);
        this.reason = reason;
    }

    public Component getReason() {
        return reason;
    }
}
