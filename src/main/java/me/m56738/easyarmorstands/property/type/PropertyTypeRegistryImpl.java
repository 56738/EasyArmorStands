package me.m56738.easyarmorstands.property.type;

import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeRegistry;
import me.m56738.easyarmorstands.property.PropertyTree;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

public class PropertyTypeRegistryImpl implements PropertyTypeRegistry {
    private final Map<Key, PropertyType<?>> types = new LinkedHashMap<>();
    private final Map<PropertyType<?>, PropertyTypeDefinition<?>> definitions = new HashMap<>();
    private final Map<PropertyType<?>, List<ChildPropertyType<?, ?>>> children = new HashMap<>();
    private final Map<PropertyType<?>, PropertyTree<?>> trees = new HashMap<>();

    @Override
    public <T> void register(PropertyType<T> type, PropertyTypeDefinition<T> definition) {
        if (types.putIfAbsent(type.key(), type) != null) {
            throw new IllegalArgumentException("Property type already registered: " + type.key().asString());
        }
        definitions.put(type, definition);
    }

    @Override
    public <P, C> void registerChild(PropertyType<P> parent, PropertyType<C> child, Function<P, C> getter, BiFunction<P, C, P> setter) {
        // Make sure that both are registered
        getDefinition(parent);
        getDefinition(child);
        trees.clear();
        children.computeIfAbsent(parent, _ -> new ArrayList<>()).add(new ChildPropertyType<>(child, getter, setter));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public <P> List<ChildPropertyType<P, ?>> getChildren(PropertyType<P> parent) {
        return (List) Collections.unmodifiableList(children.getOrDefault(parent, List.of()));
    }

    @SuppressWarnings("unchecked")
    public <R> PropertyTree<R> getTree(PropertyType<R> type) {
        return (PropertyTree<R>) trees.computeIfAbsent(type, _ -> new PropertyTree<>(type, this));
    }

    /**
     * Sorts property types in the order in which they were registered. Types which are not registered come first.
     */
    public Comparator<PropertyType<?>> registrationOrder() {
        List<Key> order = List.copyOf(types.keySet());
        return Comparator.<PropertyType<?>>comparingInt(type -> order.indexOf(type.key()))
                .thenComparing(PropertyType::key);
    }

    @Override
    public void unregister(PropertyType<?> type) {
        types.remove(type.key());
        definitions.remove(type);
        children.remove(type);
        trees.clear();
    }

    @Override
    public @Nullable PropertyType<?> getTypeOrNull(Key key) {
        return types.get(key);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> @Nullable PropertyTypeDefinition<T> getDefinitionOrNull(PropertyType<T> type) {
        return (PropertyTypeDefinition<T>) definitions.get(type);
    }
}
