package me.m56738.easyarmorstands.paper.api.event;

import me.m56738.easyarmorstands.api.element.Element;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jspecify.annotations.Nullable;

/**
 * Called to check whether an element can be edited.
 * <p>
 * Can be used to prevent selecting certain elements.
 */
public class PlayerEditElementEvent extends PlayerEvent implements Cancellable {
    private static final HandlerList handlerList = new HandlerList();
    private final Element element;
    private boolean cancelled;
    private @Nullable Component cancelReason;

    public PlayerEditElementEvent(Player player, Element element) {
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

    public Element getElement() {
        return element;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        cancelled = cancel;
        if (!cancel) {
            cancelReason = null;
        }
    }

    /**
     * Cancels the event and shows the reason to the player.
     */
    public void setCancelled(Component reason) {
        cancelled = true;
        cancelReason = reason;
    }

    public @Nullable Component getCancelReason() {
        return cancelReason;
    }
}
