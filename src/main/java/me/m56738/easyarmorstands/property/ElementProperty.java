package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;

import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * A property of a single element, which is either the root property itself or one of its descendants.
 *
 * @param <R> The value type of the root property.
 */
public final class ElementProperty<R, T> implements Property<T> {
    private final RootProperty<R> root;
    private final PropertyType<T> type;
    private final PropertyTypeDefinition<T> definition;
    private final Function<R, T> getter;
    private final BiFunction<R, T, R> setter;

    ElementProperty(RootProperty<R> root, PropertyType<T> type, PropertyTypeDefinition<T> definition, Function<R, T> getter, BiFunction<R, T, R> setter) {
        this.root = root;
        this.type = type;
        this.definition = definition;
        this.getter = getter;
        this.setter = setter;
    }

    public RootProperty<R> root() {
        return root;
    }

    @Override
    public PropertyType<T> getType() {
        return type;
    }

    @Override
    public PropertyTypeDefinition<T> getDefinition() {
        return definition;
    }

    @Override
    public T getValue() {
        return extract(root.getValue());
    }

    public T extract(R rootValue) {
        return getter.apply(rootValue);
    }

    public R replace(R rootValue, T value) {
        return setter.apply(rootValue, value);
    }
}
