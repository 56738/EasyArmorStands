package me.m56738.easyarmorstands.api.property;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

/**
 * Thrown when a value could not be changed.
 * The reason is shown to the player who attempted the change.
 */
public class ValueChangeException extends Exception {
    private final Component reason;

    public ValueChangeException(Component reason) {
        super(PlainTextComponentSerializer.plainText().serialize(reason), null, false, false);
        this.reason = reason;
    }

    public Component getReason() {
        return reason;
    }
}
