package me.m56738.easyarmorstands.paper.api.event;

import me.m56738.easyarmorstands.api.element.EditableElement;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

/**
 * Called to check whether an element can be discovered by a player.
 * <p>
 * Can be used to prevent displaying buttons for certain elements.
 */
public class PlayerDiscoverElementEvent extends PlayerEvent implements Cancellable {
    private static final HandlerList handlerList = new HandlerList();
    private final EditableElement element;
    private boolean cancelled;

    public PlayerDiscoverElementEvent(Player player, EditableElement element) {
        super(player);
        this.element = element;
    }

    public static HandlerList getHandlerList() {
        return handlerList;
    }

    @Override
    public HandlerList getHandlers() {
        return handlerList;
    }

    public EditableElement getElement() {
        return element;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        cancelled = cancel;
    }
}
