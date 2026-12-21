package me.m56738.easyarmorstands.paper.api.event;

import me.m56738.easyarmorstands.api.editor.Session;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

/**
 * Called when a session is started.
 */
public class SessionStartEvent extends PlayerEvent {
    private static final HandlerList handlerList = new HandlerList();
    private final Session session;

    public SessionStartEvent(Player player, Session session) {
        super(player);
        this.session = session;
    }

    public static HandlerList getHandlerList() {
        return handlerList;
    }

    @Override
    public HandlerList getHandlers() {
        return handlerList;
    }

    public Session getSession() {
        return session;
    }
}
