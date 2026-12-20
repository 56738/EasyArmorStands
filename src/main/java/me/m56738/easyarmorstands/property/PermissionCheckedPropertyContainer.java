package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyWrapperContainer;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.event.EventDispatcher;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A property container which performs permission checks before modifying the value.
 */
public class PermissionCheckedPropertyContainer extends PropertyWrapperContainer {
    private final ElementAccessChecker accessChecker;
    private final EventDispatcher eventDispatcher;
    private final Element element;
    private final PlatformPlayer player;

    public PermissionCheckedPropertyContainer(ElementAccessChecker accessChecker, EventDispatcher eventDispatcher, Element element, PlatformPlayer player) {
        super(element.getProperties());
        this.accessChecker = accessChecker;
        this.eventDispatcher = eventDispatcher;
        this.element = element;
        this.player = player;
    }

    @Override
    protected @NotNull <T> Property<T> wrap(@NotNull Property<T> property) {
        return new PermissionCheckedPropertyWrapper<>(property, element, player, accessChecker);
    }

    @Override
    public void commit(@Nullable Component description) {
        super.commit(description);
        eventDispatcher.dispatchCommitElement(player, element);
    }
}
