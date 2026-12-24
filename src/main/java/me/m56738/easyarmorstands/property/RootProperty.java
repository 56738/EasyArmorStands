package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.property.type.ChildPropertyType;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * The value behind a registered property and all of its descendants. It is always written as a whole.
 */
public final class RootProperty<R> {
    private final Element element;
    private final ValueAccessor<R> accessor;
    private final ElementProperty<R, R> property;
    private final Map<PropertyType<?>, ElementProperty<R, ?>> properties = new LinkedHashMap<>();
    private final List<ElementProperty<R, ?>> leaves = new ArrayList<>();

    RootProperty(Element element, PropertyType<R> type, ValueAccessor<R> accessor, PropertyTypeRegistryImpl registry) {
        this.element = element;
        this.accessor = accessor;
        this.property = new ElementProperty<>(this, type, registry.getDefinition(type), Function.identity(), (_, value) -> value);
        add(property, registry);
    }

    private <P> void add(ElementProperty<R, P> property, PropertyTypeRegistryImpl registry) {
        if (properties.putIfAbsent(property.getType(), property) != null) {
            throw new IllegalArgumentException("Duplicate child property: " + property.getType().key().asString());
        }
        List<ChildPropertyType<P, ?>> children = registry.getChildren(property.getType());
        if (children.isEmpty()) {
            leaves.add(property);
        }
        for (ChildPropertyType<P, ?> child : children) {
            addChild(property, child, registry);
        }
    }

    private <P, C> void addChild(ElementProperty<R, P> parent, ChildPropertyType<P, C> child, PropertyTypeRegistryImpl registry) {
        add(new ElementProperty<>(this, child.type(), registry.getDefinition(child.type()),
                rootValue -> child.getter().apply(parent.extract(rootValue)),
                (rootValue, value) -> parent.replace(rootValue, child.setter().apply(parent.extract(rootValue), value))), registry);
    }

    public Element element() {
        return element;
    }

    public ElementProperty<R, R> property() {
        return property;
    }

    /**
     * The root property and all of its descendants.
     */
    public Map<PropertyType<?>, ElementProperty<R, ?>> properties() {
        return Collections.unmodifiableMap(properties);
    }

    /**
     * The properties without children. They don't necessarily make up the entire value.
     */
    public List<ElementProperty<R, ?>> leaves() {
        return Collections.unmodifiableList(leaves);
    }

    public boolean isLeaf(ElementProperty<?, ?> property) {
        return leaves.contains(property);
    }

    public R getValue() {
        return accessor.getValue();
    }

    /**
     * Changes the value without permission checks or history tracking.
     */
    public void setValue(R value) throws ValueChangeException {
        accessor.setValue(value);
    }
}
