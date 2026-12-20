package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.PendingChange;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import org.jetbrains.annotations.NotNull;

class PermissionCheckedPropertyWrapper<T> implements Property<T> {
    private final Property<T> property;
    private final Element element;
    private final Player player;
    private final ElementAccessChecker accessChecker;
    private Boolean hasPermissionCache;

    PermissionCheckedPropertyWrapper(Property<T> property, Element element, Player player, ElementAccessChecker accessChecker) {
        this.property = property;
        this.element = element;
        this.player = player;
        this.accessChecker = accessChecker;
    }

    private boolean hasPermission() {
        if (hasPermissionCache != null) {
            return hasPermissionCache;
        }

        boolean result = accessChecker.hasPropertyPermission(PlatformTypes.internal(player), property.getType());
        hasPermissionCache = result;
        return result;
    }

    @Override
    public @NotNull PropertyType<T> getType() {
        return property.getType();
    }

    @Override
    public @NotNull T getValue() {
        return property.getValue();
    }

    private void checkAllowed(T value) throws ValueChangeException {
        if (!hasPermission() || !accessChecker.canChangeProperty(PlatformTypes.internal(player), element, property, value)) {
            throw new ValueChangeException(Message.component("easyarmorstands.error.cannot-change"));
        }
    }

    @Override
    public void setValue(@NotNull T value) throws ValueChangeException {
        checkAllowed(value);
        property.setValue(value);
    }

    @Override
    public PendingChange prepareChange(@NotNull T value) throws ValueChangeException {
        checkAllowed(value);
        return property.prepareChange(value);
    }

    @Override
    public boolean canChange(@NotNull Player player) {
        return hasPermission();
    }
}
