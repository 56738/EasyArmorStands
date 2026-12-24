package me.m56738.easyarmorstands.paper.api.event;

import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jspecify.annotations.Nullable;

public class PlayerSpawnElementEvent extends PlayerEvent implements Cancellable {
    private static final HandlerList handlerList = new HandlerList();
    private final ElementType type;
    private final PropertyMap properties;
    private boolean cancelled;
    private @Nullable Component cancelReason;

    public PlayerSpawnElementEvent(Player player, ElementType type, PropertyMap properties) {
        super(player);
        this.type = type;
        this.properties = properties;
    }

    public static HandlerList getHandlerList() {
        return handlerList;
    }

    @Override
    public HandlerList getHandlers() {
        return handlerList;
    }

    public ElementType getType() {
        return type;
    }

    /**
     * Returns the properties which will be applied to the element. Can be modified.
     */
    public PropertyMap getProperties() {
        return properties;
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
