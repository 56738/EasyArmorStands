package me.m56738.easyarmorstands.paper.api.event;

import me.m56738.easyarmorstands.api.element.ConfigurableEntityElement;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;

/**
 * Called when an entity element is being initialized.
 * <p>
 * Allows {@link me.m56738.easyarmorstands.api.property.PropertyRegistry#register(me.m56738.easyarmorstands.api.property.type.PropertyType, me.m56738.easyarmorstands.api.property.ValueAccessor) registering} custom
 * properties into the {@link ConfigurableEntityElement#getProperties() property container} of the
 * {@link #getElement() element}.
 */
public class EntityElementInitializeEvent extends EntityEvent {
    private static final HandlerList handlerList = new HandlerList();
    private final ConfigurableEntityElement<?> element;

    public EntityElementInitializeEvent(Entity entity, ConfigurableEntityElement<?> element) {
        super(entity);
        this.element = element;
    }

    public static HandlerList getHandlerList() {
        return handlerList;
    }

    @Override
    public HandlerList getHandlers() {
        return handlerList;
    }

    public ConfigurableEntityElement<?> getElement() {
        return element;
    }
}
