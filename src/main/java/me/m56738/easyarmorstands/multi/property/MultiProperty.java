package me.m56738.easyarmorstands.multi.property;

import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.PropertyType;

import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class MultiProperty<T> implements Property<T> {
    private final PropertyType<T> type;
    private final List<Property<T>> properties = new ArrayList<>();

    public MultiProperty(PropertyType<T> type) {
        this.type = type;
    }

    public void addProperty(Property<T> property) {
        properties.add(property);
    }

    public List<Property<T>> getProperties() {
        return Collections.unmodifiableList(properties);
    }

    boolean isEmpty() {
        return properties.isEmpty();
    }

    @Override
    public PropertyType<T> getType() {
        return type;
    }

    @Override
    public PropertyTypeDefinition<T> getDefinition() {
        return properties.getFirst().getDefinition();
    }

    @Override
    public T getValue() {
        Map<T, Integer> votes = new HashMap<>();
        for (Property<T> property : properties) {
            votes.merge(property.getValue(), 1, Integer::sum);
        }

        T best = null;
        int bestVotes = 0;
        for (Map.Entry<T, Integer> entry : votes.entrySet()) {
            int n = entry.getValue();
            if (n > bestVotes) {
                best = entry.getKey();
                bestVotes = n;
            }
        }
        return Objects.requireNonNull(best);
    }
}
