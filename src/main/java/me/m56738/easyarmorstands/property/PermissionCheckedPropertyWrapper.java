package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.PendingChange;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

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

        boolean result = Permissions.canChange(PlatformTypes.internal(player), property.getType());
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

    private boolean isAllowed(T value) {
        if (!hasPermission()) {
            return false;
        }
        return accessChecker.canChangeProperty(PlatformTypes.internal(player), element, property, value);
    }

    @Override
    public boolean setValue(@NotNull T value) {
        if (!isAllowed(value)) {
            return false;
        }
        return property.setValue(value);
    }

    @Override
    public @Nullable PendingChange prepareChange(@NotNull T value) {
        if (!isAllowed(value)) {
            return null;
        }
        return property.prepareChange(value);
    }

    @Override
    public boolean canChange(@NotNull Player player) {
        return hasPermission();
    }

    @Override
    public void commit(@Nullable Component description) {
        property.commit(description);
    }
}
