package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.property.PendingChange;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

class ImmutableProperty<T> implements Property<T> {
    private final PropertyType<T> type;
    private final T value;

    ImmutableProperty(PropertyType<T> type, T value) {
        this.type = Objects.requireNonNull(type);
        this.value = Objects.requireNonNull(value);
    }

    @Override
    public @NotNull PropertyType<T> getType() {
        return type;
    }

    @Override
    public @NotNull T getValue() {
        return value;
    }

    @Override
    public void setValue(@NotNull T value) throws ValueChangeException {
        throw new ValueChangeException(Message.component("easyarmorstands.error.cannot-change"));
    }

    @Override
    public PendingChange prepareChange(@NotNull T value) throws ValueChangeException {
        throw new ValueChangeException(Message.component("easyarmorstands.error.cannot-change"));
    }

    @Override
    public boolean canChange(@NotNull Player player) {
        return false;
    }
}
