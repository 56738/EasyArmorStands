package me.m56738.easyarmorstands.paper.api.event;

import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerCreateElementEvent extends PlayerEvent implements Cancellable {
    private static final HandlerList handlerList = new HandlerList();
    private final ElementType type;
    private final PropertyContainer properties;
    private boolean cancelled;

    public PlayerCreateElementEvent(Player player, ElementType type, PropertyContainer properties) {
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

    public PropertyContainer getProperties() {
        return properties;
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
