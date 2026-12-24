package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.property.ElementProperty;
import me.m56738.easyarmorstands.property.PropertyTree;

import java.util.List;

/**
 * @param nodes The changed parts of the value. Everything else is kept when applying it to another value.
 */
public record PropertyChange<R>(PropertyTree<R> tree, List<PropertyTree.Node<R, ?>> nodes, R original, R value) {
    static <R, T> PropertyChange<R> of(ElementProperty<R, T> property, T value) {
        R original = property.root().getValue();
        return new PropertyChange<>(property.root().tree(), List.of(property.node()), original, property.replace(original, value));
    }

    private static <R> PropertyChange<R> between(PropertyTree<R> tree, R original, R value) {
        return new PropertyChange<>(tree, tree.findDifferences(original, value), original, value);
    }

    public PropertyType<R> type() {
        return tree.type();
    }

    public boolean isEffective() {
        return !original.equals(value);
    }

    PropertyChange<R> reverse() {
        return new PropertyChange<>(tree, nodes, value, original);
    }

    R applyTo(R current) {
        return current.equals(original) ? value : tree.copy(nodes, value, current);
    }

    public PropertyChange<R> startingFrom(R current) {
        return between(tree, current, isEffective() ? applyTo(current) : current);
    }

    @SuppressWarnings("unchecked")
    PropertyChange<R> merge(PropertyChange<?> next) {
        PropertyChange<R> change = (PropertyChange<R>) next;
        // The later one may start from a value which doesn't contain this change yet, or was also changed by something else
        R before = reverse().applyTo(change.original);
        R after = applyTo(change.original);
        return between(tree, before, change.applyTo(after));
    }
}
