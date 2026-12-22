package me.m56738.easyarmorstands.fabric.api.event;

import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

/**
 * The result of a cancellable event callback.
 */
public final class EventResult {
    private static final EventResult ALLOW = new EventResult(false, null);
    private static final EventResult DENY = new EventResult(true, null);

    private final boolean denied;
    private final @Nullable Component reason;

    private EventResult(boolean denied, @Nullable Component reason) {
        this.denied = denied;
        this.reason = reason;
    }

    public static EventResult allow() {
        return ALLOW;
    }

    public static EventResult deny() {
        return DENY;
    }

    /**
     * Denies the action and shows the reason to the player.
     */
    public static EventResult deny(Component reason) {
        return new EventResult(true, reason);
    }

    public boolean isDenied() {
        return denied;
    }

    public @Nullable Component getReason() {
        return reason;
    }
}
