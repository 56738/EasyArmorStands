package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import me.m56738.easyarmorstands.history.action.Action;
import me.m56738.easyarmorstands.history.action.CreateAction;
import me.m56738.easyarmorstands.history.action.DestroyAction;
import me.m56738.easyarmorstands.history.action.PropertyAction;
import me.m56738.easyarmorstands.history.action.ReplaceAction;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.property.PropertyTree;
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

final class ChangeSummary {
    private static final int MAX_NAMES = 4;
    private static final int MAX_DETAILS = 16;

    private ChangeSummary() {
    }

    /**
     * @param description The text of the line, or null to describe the spawned and destroyed elements, or the changed
     *                    properties if there are none.
     */
    static Component create(PropertyTypeRegistryImpl registry, List<Action> actions, @Nullable Component description) {
        Map<PropertyType<?>, Entry<?>> entries = new TreeMap<>(registry.registrationOrder());
        List<ElementType> spawned = new ArrayList<>();
        List<ElementType> destroyed = new ArrayList<>();
        for (Action action : actions) {
            switch (action) {
                case CreateAction create -> spawned.add(create.state().type());
                case DestroyAction destroy -> destroyed.add(destroy.state().type());
                case ReplaceAction replace -> {
                    destroyed.add(replace.destroy().state().type());
                    spawned.add(replace.create().state().type());
                }
                case PropertyAction property -> {
                    for (PropertyChange<?> change : property.changes().values()) {
                        add(entries, change);
                    }
                }
            }
        }

        boolean onlyProperties = spawned.isEmpty() && destroyed.isEmpty();
        Component line = description;
        if (line == null) {
            line = onlyProperties ? describe(entries.values()) : describe(spawned, destroyed);
        }
        if (onlyProperties && actions.size() > 1) {
            line = Message.component("easyarmorstands.change.multiple", line, Component.text(actions.size()));
        }
        return entries.isEmpty() ? line : line.hoverEvent(describeValues(entries.values()));
    }

    private static Component describe(List<ElementType> spawned, List<ElementType> destroyed) {
        List<Component> parts = new ArrayList<>();
        describe(parts, spawned, "easyarmorstands.change.spawn");
        describe(parts, destroyed, "easyarmorstands.change.destroy");
        return Component.join(JoinConfiguration.commas(true), parts);
    }

    private static void describe(List<Component> parts, List<ElementType> types, String key) {
        if (types.size() == 1) {
            parts.add(Message.component(key, types.getFirst().getDisplayName()));
        } else if (types.size() > 1) {
            parts.add(Message.component(key + ".multiple", Component.text(types.size())));
        }
    }

    private static <R> void add(Map<PropertyType<?>, Entry<?>> entries, PropertyChange<R> change) {
        for (PropertyTree.Node<R, ?> node : change.nodes()) {
            add(entries, node, change);
        }
    }

    @SuppressWarnings("unchecked")
    private static <R, T> void add(Map<PropertyType<?>, Entry<?>> entries, PropertyTree.Node<R, T> node, PropertyChange<R> change) {
        Entry<T> entry = (Entry<T>) entries.computeIfAbsent(node.type(), _ -> new Entry<>(node.definition()));
        entry.oldValues.add(node.extract(change.original()));
        entry.newValues.add(node.extract(change.value()));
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
