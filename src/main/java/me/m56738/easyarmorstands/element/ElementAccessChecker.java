package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.api.element.DestroyableElement;
import me.m56738.easyarmorstands.api.element.EditableElement;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.event.EventDispatcher;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ElementAccessChecker {
    private final EventDispatcher eventDispatcher;

    public ElementAccessChecker(EventDispatcher eventDispatcher) {
        this.eventDispatcher = eventDispatcher;
    }

    public boolean canCreate(PlatformPlayer player, ElementType type, PropertyContainer properties) {
        if (!type.canSpawn(player)) {
            return false;
        }
        return eventDispatcher.dispatchCreateElement(player, type, properties);
    }

    public boolean canDestroy(PlatformPlayer player, DestroyableElement element) {
        if (!element.canDestroy(player)) {
            return false;
        }
        return eventDispatcher.dispatchDestroyElement(player, element);
    }

    public boolean canEdit(PlatformPlayer player, EditableElement element) {
        if (!element.canEdit(player)) {
            return false;
        }
        return eventDispatcher.dispatchEditElement(player, element);
    }

    public boolean canDiscover(PlatformPlayer player, EditableElement element) {
        if (!element.canEdit(player)) {
            return false;
        }
        return eventDispatcher.dispatchDiscoverElement(player, element);
    }

    public <T> boolean canChangeProperty(PlatformPlayer player, Element element, Property<T> property, T value) {
        if (!element.isValid()) {
            return false;
        }
        return eventDispatcher.dispatchEditProperty(player, element, property, property.getValue(), value);
    }
}
