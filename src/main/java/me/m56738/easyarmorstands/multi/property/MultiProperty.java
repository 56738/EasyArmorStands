package me.m56738.easyarmorstands.multi.property;

import me.m56738.easyarmorstands.api.property.PendingChange;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.PropertyType;

import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import java.util.ArrayList;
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

    /**
     * Succeeds if the value of at least one element was changed.
     */
    @Override
    public void setValue(T value) throws ValueChangeException {
        ValueChangeException failure = null;
        boolean changed = false;
        for (Property<T> property : properties) {
            try {
                property.setValue(value);
                changed = true;
            } catch (ValueChangeException e) {
                failure = e;
            }
        }
        if (!changed && failure != null) {
            throw failure;
        }
    }

    /**
     * Prepares the change for every element which allows it.
     */
    @Override
    public PendingChange prepareChange(T value) throws ValueChangeException {
        ValueChangeException failure = null;
        List<PendingChange> changes = new ArrayList<>(properties.size());
        for (Property<T> property : properties) {
            try {
                changes.add(property.prepareChange(value));
            } catch (ValueChangeException e) {
                failure = e;
            }
        }
        if (changes.isEmpty() && failure != null) {
            throw failure;
        }
        return new MultiPendingChange(changes);
    }

    @Override
    public boolean canChange() {
        for (Property<T> property : properties) {
            if (property.canChange()) {
                return true;
            }
        }
        return false;
    }
}
