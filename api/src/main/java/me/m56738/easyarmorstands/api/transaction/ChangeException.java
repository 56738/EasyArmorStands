package me.m56738.easyarmorstands.api.transaction;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

/**
 * Thrown when a change could not be performed.
 * The reason is shown to the player who attempted it.
 */
public class ChangeException extends Exception {
    private final Component reason;

    public ChangeException(Component reason) {
        super(PlainTextComponentSerializer.plainText().serialize(reason), null, false, false);
        this.reason = reason;
    }

    public Component getReason() {
        return reason;
    }
}
