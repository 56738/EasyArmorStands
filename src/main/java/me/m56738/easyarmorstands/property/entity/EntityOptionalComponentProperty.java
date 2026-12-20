package me.m56738.easyarmorstands.property.entity;

import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

@NullMarked
public class EntityOptionalComponentProperty implements Property<Optional<Component>> {
    private final PropertyType<Optional<Component>> type;
    private final PlatformEntity entity;
    private final Supplier<@Nullable Component> getter;
    private final Consumer<@Nullable Component> setter;

    public EntityOptionalComponentProperty(PropertyType<Optional<Component>> type, PlatformEntity entity, Supplier<@Nullable Component> getter, Consumer<@Nullable Component> setter) {
        this.type = type;
        this.entity = entity;
        this.getter = getter;
        this.setter = setter;
    }

    @Override
    public PropertyType<Optional<Component>> getType() {
        return type;
    }

    @Override
    public Optional<Component> getValue() {
        Component realText = getter.get();
        if (realText == null) {
            return Optional.empty();
        }
        return Optional.of(EntityComponentProperty.resolveValue(entity, type.key(), realText));
    }

    @Override
    public boolean setValue(Optional<Component> value) {
        setter.accept(value.orElse(null));
        EntityComponentProperty.saveValue(entity, type.key(), value.orElse(null));
        return true;
    }
}
