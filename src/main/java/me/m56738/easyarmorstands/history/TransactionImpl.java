package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.Transaction;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.history.action.Action;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.multi.property.MultiProperty;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.property.ElementProperty;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

class TransactionImpl implements Transaction {
    private final EasyArmorStandsCommon eas;
    private final @Nullable PlatformPlayer player;
    private final @Nullable TransactionImpl parent;
    private final Map<ChangeKey, Change<?>> changes = new LinkedHashMap<>();
    private @Nullable Component description;
    private boolean closed;

    TransactionImpl(EasyArmorStandsCommon eas, @Nullable PlatformPlayer player) {
        this(eas, player, null);
    }

    private TransactionImpl(EasyArmorStandsCommon eas, @Nullable PlatformPlayer player, @Nullable TransactionImpl parent) {
        this.eas = eas;
        this.player = player;
        this.parent = parent;
    }

    private static IllegalArgumentException unsupported(Property<?> property) {
        return new IllegalArgumentException("Property does not belong to an element: " + property.getType().key().asString());
    }

    @Override
    public <T> void set(Property<T> property, T value) throws ValueChangeException {
        checkOpen();
        Objects.requireNonNull(value);
        switch (property) {
            case ElementProperty<T> elementProperty -> {
                if (!Objects.equals(elementProperty.getValue(), value)) {
                    check(elementProperty, value);
                    apply(elementProperty, value);
                }
            }
            case MultiProperty<T> multiProperty -> {
                try (Transaction step = begin()) {
                    for (Property<T> member : multiProperty.getProperties()) {
                        step.set(member, value);
                    }
                    step.commit();
                }
            }
            default -> throw unsupported(property);
        }
    }

    @Override
    public Transaction begin() {
        checkOpen();
        return new TransactionImpl(eas, player, this);
    }

    private void checkOpen() {
        if (closed) {
            throw new IllegalStateException("Transaction is closed");
        }
    }

    private <T> void check(ElementProperty<T> property, T value) throws ValueChangeException {
        if (player != null) {
            eas.elementAccessChecker().checkChangeProperty(player, property.element(), property, value);
        }
    }

    private <T> void apply(ElementProperty<T> property, T value) throws ValueChangeException {
        T oldValue = property.getValue();
        if (Objects.equals(oldValue, value)) {
            return;
        }
        property.setValue(value);

        record(new Change<>(property, oldValue, value));
    }

    private <T> void record(Change<T> change) {
        ChangeKey key = new ChangeKey(change.property().element(), change.property().getType());
        @SuppressWarnings("unchecked")
        Change<T> previous = (Change<T>) changes.get(key);
        changes.put(key, previous != null ? new Change<>(change.property(), previous.originalValue(), change.value()) : change);
    }

    @Override
    public void setDescription(@Nullable Component description) {
        this.description = description;
    }

    @Override
    public void commit() {
        if (parent != null) {
            commitTo(parent);
        } else if (player != null) {
            commitToHistory(player);
        } else {
            clear();
        }
    }

    private void clear() {
        changes.clear();
        description = null;
    }

    private void commitTo(TransactionImpl parent) {
        changes.values().forEach(parent::record);
        if (description != null && !changes.isEmpty()) {
            parent.description = description;
        }
        clear();
    }

    private void commitToHistory(PlatformPlayer player) {
        List<Action> actions = new ArrayList<>();
        Set<Element> elements = new LinkedHashSet<>();
        for (Change<?> change : changes.values()) {
            if (change.isEffective()) {
                actions.add(change.createAction(eas));
                elements.add(change.property().element());
            }
        }

        if (description == null && elements.size() > 1) {
            description = Message.component("easyarmorstands.history.edit-multiple", Component.text(elements.size()));
        }
        eas.historyManager().getHistory(player).push(actions, description);

        // Listeners must not be able to cause a revert of changes which are already in the history
        clear();

        for (Element element : elements) {
            eas.eventDispatcher().dispatchCommitElement(player, element);
        }
    }

    @Override
    public void revert() throws ValueChangeException {
        ValueChangeException failure = null;
        for (Map.Entry<ChangeKey, Change<?>> entry : List.copyOf(changes.entrySet()).reversed()) {
            Change<?> change = entry.getValue();
            if (change.property().element().isValid()) {
                try {
                    change.revert();
                } catch (ValueChangeException e) {
                    failure = e;
                    continue;
                }
            }
            changes.remove(entry.getKey());
        }
        if (failure != null) {
            throw failure;
        }
        description = null;
    }

    @Override
    public void close() {
        try {
            revert();
        } catch (ValueChangeException e) {
            // Keep track of what is left
            commit();
        }
        closed = true;
    }

    private record ChangeKey(Element element, PropertyType<?> type) {
    }

    private record Change<T>(ElementProperty<T> property, T originalValue, T value) {
        boolean isEffective() {
            return !Objects.equals(originalValue, value);
        }

        Action createAction(EasyArmorStandsCommon eas) {
            return eas.actionFactory().changeProperty(property.element(), property.getType(), property.getDefinition(), originalValue, value);
        }

        void revert() throws ValueChangeException {
            property.setValue(originalValue);
        }
    }
}
