package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import me.m56738.easyarmorstands.property.type.ChildPropertyType;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * @param <R> The value type of the root property.
 */
public final class PropertyTree<R> {
    private final Node<R, R> root;
    private final Map<PropertyType<?>, Node<R, ?>> nodes = new LinkedHashMap<>();
    // They don't necessarily make up the entire value
    private final List<Node<R, ?>> leaves = new ArrayList<>();

    public PropertyTree(PropertyType<R> type, PropertyTypeRegistryImpl registry) {
        this.root = new Node<>(type, registry.getDefinition(type), Function.identity(), (_, value) -> value);
        add(root, registry);
    }

    private <P> void add(Node<R, P> node, PropertyTypeRegistryImpl registry) {
        if (nodes.putIfAbsent(node.type, node) != null) {
            throw new IllegalArgumentException("Duplicate child property: " + node.type.key().asString());
        }
        List<ChildPropertyType<P, ?>> children = registry.getChildren(node.type);
        if (children.isEmpty()) {
            leaves.add(node);
        }
        for (ChildPropertyType<P, ?> child : children) {
            addChild(node, child, registry);
        }
    }

    private <P, C> void addChild(Node<R, P> parent, ChildPropertyType<P, C> child, PropertyTypeRegistryImpl registry) {
        add(new Node<>(child.type(), registry.getDefinition(child.type()),
                rootValue -> child.getter().apply(parent.extract(rootValue)),
                (rootValue, value) -> parent.replace(rootValue, child.setter().apply(parent.extract(rootValue), value))), registry);
    }

    public PropertyType<R> type() {
        return root.type;
    }

    public Collection<Node<R, ?>> nodes() {
        return Collections.unmodifiableCollection(nodes.values());
    }

    /**
     * Returns the most specific properties, or the root property if its descendants don't cover all differences.
     */
    public List<Node<R, ?>> findDifferences(R from, R to) {
        List<Node<R, ?>> differences = new ArrayList<>();
        for (Node<R, ?> leaf : leaves) {
            if (!Objects.equals(leaf.extract(from), leaf.extract(to))) {
                differences.add(leaf);
            }
        }
        return copy(differences, to, from).equals(to) ? differences : List.of(root);
    }

    public R copy(List<Node<R, ?>> nodes, R source, R target) {
        for (Node<R, ?> node : nodes) {
            target = copy(node, source, target);
        }
        return target;
    }

    private <T> R copy(Node<R, T> node, R source, R target) {
        return node.replace(target, node.extract(source));
    }

    public record Node<R, T>(
            PropertyType<T> type,
            PropertyTypeDefinition<T> definition,
            Function<R, T> getter,
            BiFunction<R, T, R> setter) {
        public T extract(R rootValue) {
            return getter.apply(rootValue);
        }

        public R replace(R rootValue, T value) {
            // Keep the same object if possible, because it may not implement equals
            return Objects.equals(extract(rootValue), value) ? rootValue : setter.apply(rootValue, value);
        }
    }
}
