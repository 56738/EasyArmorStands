package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyBatch;
import me.m56738.easyarmorstands.api.property.Transaction;
import me.m56738.easyarmorstands.api.property.TransactionResult;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.history.action.Action;
import me.m56738.easyarmorstands.history.action.CompositeAction;
import me.m56738.easyarmorstands.history.action.PropertyAction;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.multi.property.MultiProperty;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.property.ElementProperty;
import me.m56738.easyarmorstands.property.RootProperty;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

class TransactionImpl implements Transaction {
    private final EasyArmorStandsCommon eas;
    private final @Nullable PlatformPlayer player;
    private final boolean addToHistory;
    private final @Nullable TransactionImpl parent;
    // Changes never overlap: Contains either the root property or some of its leaves, but not both
    private final Map<PropertyKey, Change<?, ?>> changes = new LinkedHashMap<>();
    private boolean committed;
    private boolean closed;

    TransactionImpl(EasyArmorStandsCommon eas, @Nullable PlatformPlayer player, boolean addToHistory) {
        this(eas, player, addToHistory, null);
    }

    private TransactionImpl(EasyArmorStandsCommon eas, @Nullable PlatformPlayer player, boolean addToHistory, @Nullable TransactionImpl parent) {
        this.eas = eas;
        this.player = player;
        this.addToHistory = addToHistory;
        this.parent = parent;
    }

    @Override
    public <T> void set(Property<T> property, T value) throws ValueChangeException {
        batch(batch -> batch.set(property, value));
    }

    @Override
    public void batch(Consumer<PropertyBatch> changes) throws ValueChangeException {
        checkOpen();
        BatchImpl batch = new BatchImpl();
        changes.accept(batch);

        List<RootWrite<?>> writes = new ArrayList<>();
        for (RootWrite<?> write : combine(batch.assignments)) {
            if (write.isEffective()) {
                writes.add(write);
            }
        }

        for (RootWrite<?> write : writes) {
            check(write);
        }

        try (TransactionImpl step = begin()) {
            for (RootWrite<?> write : writes) {
                step.apply(write);
            }
            step.commit();
        }
    }

    @Override
    public TransactionImpl begin() {
        checkOpen();
        return new TransactionImpl(eas, player, addToHistory, this);
    }

    private void checkOpen() {
        if (committed) {
            throw new IllegalStateException("Transaction is already committed");
        }
        if (closed) {
            throw new IllegalStateException("Transaction is closed");
        }
    }

    /**
     * Combines changes of properties with the same root, starting from the current value of the root.
     */
    private static Collection<RootWrite<?>> combine(List<Assignment<?, ?>> assignments) {
        Map<PropertyKey, RootWrite<?>> writes = new LinkedHashMap<>();
        for (Assignment<?, ?> assignment : assignments) {
            combine(writes, assignment);
        }
        return writes.values();
    }

    private static <R, T> void combine(Map<PropertyKey, RootWrite<?>> writes, Assignment<R, T> assignment) {
        RootProperty<R> root = assignment.property().root();
        @SuppressWarnings("unchecked")
        RootWrite<R> previous = (RootWrite<R>) writes.get(PropertyKey.of(root));
        R value = previous != null ? previous.value() : root.getValue();
        writes.put(PropertyKey.of(root), new RootWrite<>(root,
                assignment.property().replace(value, assignment.value()),
                (previous == null || previous.leavesOnly()) && root.isLeaf(assignment.property())));
    }

    private <R> void check(RootWrite<R> write) throws ValueChangeException {
        if (player == null) {
            return;
        }
        RootProperty<R> root = write.root();
        R oldValue = root.getValue();
        for (ElementProperty<R, ?> property : root.properties().values()) {
            if (!Objects.equals(property.extract(oldValue), property.extract(write.value())) && !property.getDefinition().canChange(player)) {
                throw new ValueChangeException(Message.component("easyarmorstands.error.cannot-change"));
            }
        }
        eas.elementAccessChecker().checkChangeProperty(player, root.element(), root.property(), write.value());
    }

    private <R> void apply(RootWrite<R> write) throws ValueChangeException {
        List<Change<R, ?>> changes = write.findChanges();
        write.perform();
        changes.forEach(this::record);
    }

    private <R, T> void record(Change<R, T> change) {
        RootProperty<R> root = change.property().root();
        PropertyKey rootKey = PropertyKey.of(root);
        PropertyKey key = PropertyKey.of(change.property());
        @SuppressWarnings("unchecked")
        Change<R, R> rootChange = (Change<R, R>) changes.get(rootKey);
        if (rootChange != null) {
            // The entire value is already being tracked
            changes.put(rootKey, new Change<>(root.property(), rootChange.originalValue(),
                    change.property().replace(rootChange.value(), change.value())));
        } else if (key.equals(rootKey)) {
            changes.put(key, absorbLeaves(change));
        } else {
            @SuppressWarnings("unchecked")
            Change<R, T> previous = (Change<R, T>) changes.get(key);
            changes.put(key, previous != null ? new Change<>(change.property(), previous.originalValue(), change.value()) : change);
        }
    }

    /**
     * Removes the previous changes of the leaves and includes them in a change of their root.
     */
    @SuppressWarnings("unchecked")
    private <R, T> Change<R, T> absorbLeaves(Change<R, T> rootChange) {
        ElementProperty<R, T> property = rootChange.property();
        PropertyKey rootKey = PropertyKey.of(property);
        R originalValue = property.replace(property.root().getValue(), rootChange.originalValue());
        for (Iterator<Change<?, ?>> iterator = changes.values().iterator(); iterator.hasNext(); ) {
            Change<?, ?> change = iterator.next();
            if (PropertyKey.of(change.property().root()).equals(rootKey)) {
                originalValue = ((Change<R, ?>) change).restoreOriginal(originalValue);
                iterator.remove();
            }
        }
        return new Change<>(property, property.extract(originalValue), rootChange.value());
    }

    @Override
    public TransactionResult commit(@Nullable Component description) {
        checkOpen();
        TransactionResultImpl result = new TransactionResultImpl(eas.getPropertyTypeRegistry(), effectiveChanges(), description);
        if (parent != null) {
            changes.values().forEach(parent::record);
        } else if (player != null) {
            commitAs(player, result);
        }
        committed = true;
        return result;
    }

    private Map<Element, List<PropertyAction.Change<?>>> effectiveChanges() {
        Map<Element, List<PropertyAction.Change<?>>> elements = new LinkedHashMap<>();
        for (Change<?, ?> change : changes.values()) {
            if (change.isEffective()) {
                elements.computeIfAbsent(change.property().root().element(), _ -> new ArrayList<>())
                        .add(change.toActionChange());
            }
        }
        return elements;
    }

    private void commitAs(PlatformPlayer player, TransactionResultImpl result) {
        if (addToHistory && result.hasChanges()) {
            addToHistory(player, result);
        }

        // Listeners must not be able to cause a revert of changes which are already in the history
        committed = true;

        for (Element element : result.changes().keySet()) {
            eas.eventDispatcher().dispatchCommitElement(player, element);
        }
    }

    private void addToHistory(PlatformPlayer player, TransactionResultImpl result) {
        Component description = result.getDescription();
        List<Action> actions = new ArrayList<>();
        result.changes().forEach((element, changes) -> actions.add(eas.actionFactory().changeProperties(element, changes, description)));
        eas.historyManager().getHistory(player).push(actions.size() == 1 ? actions.getFirst() : new CompositeAction(actions, description));
    }

    @Override
    public void revert() throws ValueChangeException {
        checkOpen();
        changes.values().removeIf(change -> !change.property().root().element().isValid());

        List<Assignment<?, ?>> assignments = new ArrayList<>();
        for (Change<?, ?> change : List.copyOf(changes.values()).reversed()) {
            assignments.add(change.toRevertAssignment());
        }

        ValueChangeException failure = null;
        for (RootWrite<?> write : combine(assignments)) {
            try {
                write.perform();
            } catch (ValueChangeException e) {
                failure = e;
                continue;
            }
            PropertyKey root = PropertyKey.of(write.root());
            changes.values().removeIf(change -> PropertyKey.of(change.property().root()).equals(root));
        }
        if (failure != null) {
            throw failure;
        }
    }

    @Override
    public void close() {
        if (!committed && !closed) {
            try {
                revert();
            } catch (ValueChangeException e) {
                // Keep track of what is left
                commit();
            }
        }
        closed = true;
    }

    private static class BatchImpl implements PropertyBatch {
        private final List<Assignment<?, ?>> assignments = new ArrayList<>();

        @Override
        public <T> void set(Property<T> property, T value) {
            Objects.requireNonNull(value);
            switch (property) {
                case ElementProperty<?, T> elementProperty ->
                        assignments.add(new Assignment<>(elementProperty, value));
                case MultiProperty<T> multiProperty -> {
                    for (Property<T> member : multiProperty.getProperties()) {
                        set(member, value);
                    }
                }
                default -> throw new IllegalArgumentException(
                        "Property does not belong to an element: " + property.getType().key().asString());
            }
        }
    }

    private record PropertyKey(Element element, PropertyType<?> type) {
        static PropertyKey of(ElementProperty<?, ?> property) {
            return new PropertyKey(property.root().element(), property.getType());
        }

        static PropertyKey of(RootProperty<?> root) {
            return of(root.property());
        }
    }

    private record Assignment<R, T>(ElementProperty<R, T> property, T value) {
    }

    /**
     * @param leavesOnly Whether only leaves were assigned, so there can't be any other changes.
     */
    private record RootWrite<R>(RootProperty<R> root, R value, boolean leavesOnly) {
        boolean isEffective() {
            return !findChanges().isEmpty();
        }

        /**
         * Returns the changed leaves, or the root if that wouldn't include all changes.
         */
        List<Change<R, ?>> findChanges() {
            R oldValue = root.getValue();
            R expectedValue = oldValue;
            List<Change<R, ?>> changes = new ArrayList<>();
            for (ElementProperty<R, ?> leaf : root.leaves()) {
                Change<R, ?> change = Change.between(leaf, oldValue, value);
                if (change.isEffective()) {
                    changes.add(change);
                    expectedValue = change.perform(expectedValue);
                }
            }
            if (!leavesOnly && !Objects.equals(expectedValue, value)) {
                return List.of(new Change<>(root.property(), oldValue, value));
            }
            return changes;
        }

        void perform() throws ValueChangeException {
            root.setValue(value);
        }
    }

    private record Change<R, T>(ElementProperty<R, T> property, T originalValue, T value) {
        static <R, T> Change<R, T> between(ElementProperty<R, T> property, R oldRootValue, R newRootValue) {
            return new Change<>(property, property.extract(oldRootValue), property.extract(newRootValue));
        }

        boolean isEffective() {
            return !Objects.equals(originalValue, value);
        }

        R perform(R rootValue) {
            return property.replace(rootValue, value);
        }

        R restoreOriginal(R rootValue) {
            return property.replace(rootValue, originalValue);
        }

        Assignment<R, T> toRevertAssignment() {
            return new Assignment<>(property, originalValue);
        }

        PropertyAction.Change<T> toActionChange() {
            return new PropertyAction.Change<>(property.getType(), property.getDefinition(), originalValue, value);
        }
    }
}
