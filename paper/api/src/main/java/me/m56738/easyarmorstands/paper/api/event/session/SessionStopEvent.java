package me.m56738.easyarmorstands.paper.api.event.session;

import me.m56738.easyarmorstands.api.editor.Session;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a session is stopped.
 */
public class SessionStopEvent extends SessionEvent {
    private static final HandlerList handlerList = new HandlerList();

    public SessionStopEvent(@NotNull Session session, @NotNull Player player) {
        super(session, player);
    }

    public static @NotNull HandlerList getHandlerList() {
        return handlerList;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return handlerList;
    }
}
