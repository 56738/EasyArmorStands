package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementDestroyException;
import me.m56738.easyarmorstands.api.element.ElementSelectException;
import me.m56738.easyarmorstands.api.element.ElementSpawnException;
import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import me.m56738.easyarmorstands.event.EventCancelledException;
import me.m56738.easyarmorstands.event.EventDispatcher;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.property.ImmutablePropertyContainer;
import net.kyori.adventure.text.Component;

import java.util.Objects;

public class ElementAccessChecker {
    private final EventDispatcher eventDispatcher;

    public ElementAccessChecker(EventDispatcher eventDispatcher) {
        this.eventDispatcher = eventDispatcher;
    }

    private static Component getReason(EventCancelledException e, String fallbackKey) {
        return Objects.requireNonNullElseGet(e.getReason(), () -> Message.component(fallbackKey));
    }

    public void checkSpawn(PlatformPlayer player, ElementType type, PropertyContainer properties) throws ElementSpawnException {
        if (!type.canSpawn(player)) {
            throw new ElementSpawnException(Message.component("easyarmorstands.error.cannot-spawn"));
        }
        try {
            eventDispatcher.dispatchSpawnElement(player, type, ImmutablePropertyContainer.of(properties));
        } catch (EventCancelledException e) {
            throw new ElementSpawnException(getReason(e, "easyarmorstands.error.cannot-spawn"));
        }
    }

    public void checkDestroy(PlatformPlayer player, Element element) throws ElementDestroyException {
        if (!element.canDestroy(player)) {
            throw new ElementDestroyException(Message.component("easyarmorstands.error.cannot-destroy"));
        }
        try {
            eventDispatcher.dispatchDestroyElement(player, element);
        } catch (EventCancelledException e) {
            throw new ElementDestroyException(getReason(e, "easyarmorstands.error.cannot-destroy"));
        }
    }

    public void checkEdit(PlatformPlayer player, Element element) throws ElementSelectException {
        if (!element.canEdit(player)) {
            throw new ElementSelectException(Message.component("easyarmorstands.error.cannot-edit"));
        }
        try {
            eventDispatcher.dispatchEditElement(player, element);
        } catch (EventCancelledException e) {
            throw new ElementSelectException(getReason(e, "easyarmorstands.error.cannot-edit"));
        }
    }

    public boolean canEdit(PlatformPlayer player, Element element) {
        try {
            checkEdit(player, element);
            return true;
        } catch (ElementSelectException e) {
            return false;
        }
    }

    public boolean canDiscover(PlatformPlayer player, Element element) {
        if (!element.canEdit(player)) {
            return false;
        }
        return eventDispatcher.dispatchDiscoverElement(player, element);
    }

    public <T> void checkChangeProperty(PlatformPlayer player, Element element, Property<T> property, PropertyTypeDefinition<T> definition, T value) throws ValueChangeException {
        if (!element.isValid() || !definition.canChange(player)) {
            throw new ValueChangeException(Message.component("easyarmorstands.error.cannot-change"));
        }
        try {
            eventDispatcher.dispatchEditProperty(player, element, property, property.getValue(), value);
        } catch (EventCancelledException e) {
            throw new ValueChangeException(getReason(e, "easyarmorstands.error.cannot-change"));
        }
    }
}
