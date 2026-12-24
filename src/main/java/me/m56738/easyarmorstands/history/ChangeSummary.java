package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import me.m56738.easyarmorstands.history.action.PropertyAction;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.format.NamedTextColor;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Describes property changes of one or more elements in a single line, with the values in its hover text.
 */
final class ChangeSummary {
    private static final int MAX_NAMES = 4;
    private static final int MAX_DETAILS = 16;

    private ChangeSummary() {
    }

    /**
     * @param elements    The changes of each element. Must not be empty.
     * @param description The text of the line, or null to list the changed properties.
     */
    static Component create(PropertyTypeRegistryImpl registry, Collection<List<PropertyAction.Change<?>>> elements, @Nullable Component description) {
        // Tools may change the coordinates in any order, which would be confusing to read
        Map<PropertyType<?>, Entry<?>> entries = new TreeMap<>(registry.registrationOrder());
        for (List<PropertyAction.Change<?>> changes : elements) {
            for (PropertyAction.Change<?> change : changes) {
                add(entries, change);
            }
        }

        Component line = description != null ? description : describe(entries.values());
        if (elements.size() > 1) {
            line = Message.component("easyarmorstands.change.multiple", line, Component.text(elements.size()));
        }
        return line.hoverEvent(describeValues(entries.values()));
    }

    @SuppressWarnings("unchecked")
    private static <T> void add(Map<PropertyType<?>, Entry<?>> entries, PropertyAction.Change<T> change) {
        Entry<T> entry = (Entry<T>) entries.computeIfAbsent(change.type(), _ -> new Entry<>(change.definition()));
        entry.oldValues.add(change.oldValue());
        entry.newValues.add(change.newValue());
    }

    private static Component describe(Collection<Entry<?>> entries) {
        List<Component> names = entries.stream().map(Entry::name).toList();
        Component list;
        if (names.size() <= MAX_NAMES) {
            list = Component.join(JoinConfiguration.commas(true), names);
        } else {
            int visible = MAX_NAMES - 1;
            list = Component.text()
                    .append(Component.join(JoinConfiguration.commas(true), names.subList(0, visible)))
                    .appendSpace()
                    .append(more(names.size() - visible))
                    .build();
        }
        return Message.component("easyarmorstands.change.properties", list);
    }

    private static Component describeValues(Collection<Entry<?>> entries) {
        List<Component> lines = new ArrayList<>();
        int visible = entries.size() <= MAX_DETAILS ? entries.size() : MAX_DETAILS - 1;
        entries.stream().limit(visible).map(Entry::describeValues).forEach(lines::add);
        if (visible < entries.size()) {
            lines.add(more(entries.size() - visible).color(NamedTextColor.GRAY));
        }
        return Component.join(JoinConfiguration.newlines(), lines);
    }

    private static Component more(int count) {
        return Message.component("easyarmorstands.change.more", Component.text(count));
    }

    private static class Entry<T> {
        private final PropertyTypeDefinition<T> definition;
        private final Set<T> oldValues = new HashSet<>();
        private final Set<T> newValues = new HashSet<>();

        private Entry(PropertyTypeDefinition<T> definition) {
            this.definition = definition;
        }

        private Component name() {
            return definition.getName().colorIfAbsent(NamedTextColor.WHITE);
        }

        private Component describeValues() {
            Component values;
            if (oldValues.size() > 1 && newValues.size() > 1) {
                values = Message.component("easyarmorstands.change.different-values");
            } else {
                values = Component.text()
                        .append(format(oldValues))
                        .append(Component.text(" → "))
                        .append(format(newValues))
                        .build();
            }
            return Component.text()
                    .color(NamedTextColor.GRAY)
                    .append(name())
                    .append(Component.text(": "))
                    .append(values)
                    .build();
        }

        private Component format(Set<T> values) {
            if (values.size() == 1) {
                return definition.getFormatter().format(values.iterator().next()).colorIfAbsent(NamedTextColor.WHITE);
            }
            return Message.component("easyarmorstands.change.different-values.count", Component.text(values.size()));
        }
    }
}
