package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.PendingChange;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.history.ChangeTracker;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

class TrackedPropertyWrapper<T> implements Property<T> {
    private final ChangeTracker tracker;
    private final Element element;
    private final Property<T> property;

    TrackedPropertyWrapper(ChangeTracker tracker, Element element, Property<T> property) {
        this.tracker = tracker;
        this.element = element;
        this.property = property;
    }

    @Override
    public @NotNull PropertyType<T> getType() {
        return property.getType();
    }

    @Override
    public @NotNull T getValue() {
        return property.getValue();
    }

    @Override
    public void setValue(@NotNull T value) throws ValueChangeException {
        Objects.requireNonNull(value);
        T oldValue = property.getValue();
        if (Objects.equals(oldValue, value)) {
            return;
        }
        property.setValue(value);
        tracker.recordChange(element, property, oldValue, value);
    }

    @Override
    public PendingChange prepareChange(@NotNull T value) throws ValueChangeException {
        PendingChange change = property.prepareChange(value);
        return new TrackedPendingChangeWrapper<>(tracker, element, property, value, change);
    }

    @Override
    public boolean canChange(@NotNull Player player) {
        return property.canChange(player);
    }
}
