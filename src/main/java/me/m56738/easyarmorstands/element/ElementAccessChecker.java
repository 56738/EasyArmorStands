package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementSelectException;
import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.transaction.ChangeDeniedException;
import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.api.transaction.ElementNotFoundException;
import me.m56738.easyarmorstands.event.EventCancelledException;
import me.m56738.easyarmorstands.event.EventDispatcher;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.property.ElementProperty;
import me.m56738.easyarmorstands.property.RootProperty;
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

    public void checkSpawn(PlatformPlayer player, ElementType type, PropertyMap properties) throws ChangeException {
        if (!type.canSpawn(player)) {
            throw new ChangeDeniedException(Message.component("easyarmorstands.error.cannot-spawn"));
        }
        try {
            eventDispatcher.dispatchSpawnElement(player, type, properties);
        } catch (EventCancelledException e) {
            throw new ChangeDeniedException(getReason(e, "easyarmorstands.error.cannot-spawn"));
        }
    }

    public void checkDestroy(PlatformPlayer player, Element element) throws ChangeException {
        if (!element.canDestroy(player)) {
            throw new ChangeDeniedException(Message.component("easyarmorstands.error.cannot-destroy"));
        }
        try {
            eventDispatcher.dispatchDestroyElement(player, element);
        } catch (EventCancelledException e) {
            throw new ChangeDeniedException(getReason(e, "easyarmorstands.error.cannot-destroy"));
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

    /**
     * Checks the property and all of its descendants which are affected by the change.
     */
    public <R> void checkChangeProperty(PlatformPlayer player, RootProperty<R> root, R oldValue, R newValue) throws ChangeException {
        if (!root.element().isValid()) {
            throw new ElementNotFoundException();
        }
        for (ElementProperty<R, ?> property : root.properties().values()) {
            if (!Objects.equals(property.extract(oldValue), property.extract(newValue)) && !property.getDefinition().canChange(player)) {
                throw new ChangeDeniedException(Message.component("easyarmorstands.error.cannot-change"));
            }
        }
        try {
            eventDispatcher.dispatchEditProperty(player, root.element(), root.property(), oldValue, newValue);
        } catch (EventCancelledException e) {
            throw new ChangeDeniedException(getReason(e, "easyarmorstands.error.cannot-change"));
        }
    }
}
