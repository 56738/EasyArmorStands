package me.m56738.easyarmorstands.event;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.element.ConfigurableEntityElement;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.menu.MenuBuilder;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;

public interface EventDispatcher {
    boolean dispatchCreateElement(PlatformPlayer player, ElementType type, PropertyContainer properties);

    boolean dispatchDestroyElement(PlatformPlayer player, Element element);

    boolean dispatchEditElement(PlatformPlayer player, Element element);

    boolean dispatchDiscoverElement(PlatformPlayer player, Element element);

    <T> boolean dispatchEditProperty(PlatformPlayer player, Element element, Property<T> property, T oldValue, T newValue);

    void dispatchCommitElement(PlatformPlayer player, Element element);

    void dispatchSessionStop(Session session);

    void dispatchSessionStart(Session session);

    void dispatchEntityElementInitialize(ConfigurableEntityElement<?> element);

    void dispatchSpawnMenuOpen(PlatformPlayer player, MenuBuilder builder);

    void dispatchElementMenuOpen(PlatformPlayer player, Element element, MenuBuilder builder, PropertyContainer properties);
}
