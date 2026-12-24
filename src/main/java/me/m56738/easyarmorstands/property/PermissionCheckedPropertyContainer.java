package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeRegistry;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.event.EventDispatcher;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

/**
 * A property container which performs permission checks before modifying the value.
 */
public class PermissionCheckedPropertyContainer extends PropertyWrapperContainer {
    private final ElementAccessChecker accessChecker;
    private final EventDispatcher eventDispatcher;
    private final PropertyTypeRegistry propertyTypeRegistry;
    private final Element element;
    private final PlatformPlayer player;

    public PermissionCheckedPropertyContainer(ElementAccessChecker accessChecker, EventDispatcher eventDispatcher, PropertyTypeRegistry propertyTypeRegistry, Element element, PlatformPlayer player) {
        super(element.getProperties());
        this.accessChecker = accessChecker;
        this.eventDispatcher = eventDispatcher;
        this.propertyTypeRegistry = propertyTypeRegistry;
        this.element = element;
        this.player = player;
    }

    @Override
    protected <T> Property<T> wrap(Property<T> property) {
        return new PermissionCheckedPropertyWrapper<>(property, propertyTypeRegistry.getDefinition(property.getType()), element, player, accessChecker);
    }

    @Override
    public void commit(@Nullable Component description) {
        super.commit(description);
        eventDispatcher.dispatchCommitElement(player, element);
    }
}
