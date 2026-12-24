package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;

/**
 * A property of a single element, which is either the root property itself or one of its descendants.
 *
 * @param <R> The value type of the root property.
 */
public final class ElementProperty<R, T> implements Property<T> {
    private final RootProperty<R> root;
    private final PropertyTree.Node<R, T> node;

    ElementProperty(RootProperty<R> root, PropertyTree.Node<R, T> node) {
        this.root = root;
        this.node = node;
    }

    public RootProperty<R> root() {
        return root;
    }

    public PropertyTree.Node<R, T> node() {
        return node;
    }

    @Override
    public PropertyType<T> getType() {
        return node.type();
    }

    @Override
    public PropertyTypeDefinition<T> getDefinition() {
        return node.definition();
    }

    @Override
    public T getValue() {
        return extract(root.getValue());
    }

    public T extract(R rootValue) {
        return node.extract(rootValue);
    }

    public R replace(R rootValue, T value) {
        return node.replace(rootValue, value);
    }
}
