package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.transaction.ChangeException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The value behind a registered property and all of its descendants. It is always written as a whole.
 */
public final class RootProperty<R> {
    private final Element element;
    private final ValueAccessor<R> accessor;
    private final PropertyTree<R> tree;
    private final Map<PropertyType<?>, ElementProperty<R, ?>> properties = new LinkedHashMap<>();

    RootProperty(Element element, PropertyTree<R> tree, ValueAccessor<R> accessor) {
        this.element = element;
        this.accessor = accessor;
        this.tree = tree;
        for (PropertyTree.Node<R, ?> node : tree.nodes()) {
            properties.put(node.type(), new ElementProperty<>(this, node));
        }
    }

    public Element element() {
        return element;
    }

    public PropertyTree<R> tree() {
        return tree;
    }

    @SuppressWarnings("unchecked")
    public ElementProperty<R, R> property() {
        return (ElementProperty<R, R>) properties.get(tree.type());
    }

    public Map<PropertyType<?>, ElementProperty<R, ?>> properties() {
        return Collections.unmodifiableMap(properties);
    }

    public R getValue() {
        return accessor.getValue();
    }

    /**
     * Changes the value without permission checks or history tracking.
     */
    public void setValue(R value) throws ChangeException {
        accessor.setValue(value);
    }
}
