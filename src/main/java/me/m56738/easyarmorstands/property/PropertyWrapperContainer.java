package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public abstract class PropertyWrapperContainer implements PropertyContainer {
    private final PropertyContainer container;

    protected PropertyWrapperContainer(PropertyContainer container) {
        this.container = container;
    }

    protected abstract <T> Property<T> wrap(Property<T> property);

    private <T> @Nullable Property<T> wrapOrNull(@Nullable Property<T> property) {
        if (property != null) {
            return wrap(property);
        } else {
            return null;
        }
    }

    @Override
    public void forEach(Consumer<Property<?>> consumer) {
        container.forEach(p -> consumer.accept(wrap(p)));
    }

    @Override
    public @Nullable <T> Property<T> getOrNull(PropertyType<T> type) {
        return wrapOrNull(container.getOrNull(type));
    }

    @Override
    public <T> Property<T> get(PropertyType<T> type) {
        return wrap(container.get(type));
    }

    @Override
    public boolean isValid() {
        return container.isValid();
    }

    @Override
    public void commit(@Nullable Component description) {
        container.commit(description);
    }
}
