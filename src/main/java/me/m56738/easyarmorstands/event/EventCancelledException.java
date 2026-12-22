package me.m56738.easyarmorstands.event;

import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

public class EventCancelledException extends Exception {
    private final @Nullable Component reason;

    public EventCancelledException(@Nullable Component reason) {
        super(null, null, false, false);
        this.reason = reason;
    }

    public @Nullable Component getReason() {
        return reason;
    }
}
