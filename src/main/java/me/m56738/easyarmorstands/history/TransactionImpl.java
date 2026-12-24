package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementReference;
import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.api.transaction.PendingElement;
import me.m56738.easyarmorstands.api.transaction.Transaction;
import me.m56738.easyarmorstands.api.transaction.TransactionResult;
import me.m56738.easyarmorstands.history.action.Action;
import me.m56738.easyarmorstands.history.action.CreateAction;
import me.m56738.easyarmorstands.history.action.DestroyAction;
import me.m56738.easyarmorstands.history.action.PropertyAction;
import me.m56738.easyarmorstands.multi.property.MultiProperty;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.property.ElementProperty;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TransactionImpl implements Transaction {
    private final EasyArmorStandsCommon eas;
    private final boolean addToHistory;
    private final @Nullable TransactionImpl parent;

    private final ActionContext context;
    private final TransactionRecorder pending = new TransactionRecorder();
    private final TransactionRecorder executed = new TransactionRecorder();
    private boolean closed;

    TransactionImpl(EasyArmorStandsCommon eas, @Nullable PlatformPlayer player, boolean addToHistory) {
        this(eas, player, addToHistory, null);
    }

    private TransactionImpl(EasyArmorStandsCommon eas, @Nullable PlatformPlayer player, boolean addToHistory, @Nullable TransactionImpl parent) {
        this.eas = eas;
        this.addToHistory = addToHistory;
        this.parent = parent;
        this.context = new ActionContext(eas, player);
        eas.historyManager().addOpenTransaction(this);
    }

    @Override
    public TransactionImpl begin() {
        checkOpen();
        return new TransactionImpl(eas, context.player(), addToHistory, this);
    }

    void add(Action action) {
        checkOpen();
        pending.record(action);
    }

    @Override
    public <T> void set(Property<T> property, T value) {
        checkOpen();
        Objects.requireNonNull(value);
        switch (property) {
            case ElementProperty<?, T> elementProperty -> add(new PropertyAction(
                    context.remember(elementProperty.root().element()),
                    PropertyChanges.of(PropertyChange.of(elementProperty, value))));
            case MultiProperty<T> multiProperty -> {
                for (Property<T> member : multiProperty.getProperties()) {
                    set(member, value);
                }
            }
            default -> throw new IllegalArgumentException(
                    "Property does not belong to an element: " + property.getType().key().asString());
        }
    }

    @Override
    public PendingElement<Element> spawn(ElementType type, PropertyMap properties) {
        return create(new ElementState(type, properties, null));
    }

    /**
     * Only includes data which is not covered by the properties if the player is allowed to copy it.
     */
    public PendingElement<Element> create(ElementState state) {
        PendingElementImpl pendingElement = new PendingElementImpl();
        add(new CreateAction(pendingElement, state.copy()));
        return pendingElement;
    }

    @Override
    public void destroy(Element element) {
        // The actual state is captured when it is performed
        ElementState state = new ElementState(element.getType(), new PropertyMap(), null);
        add(new DestroyAction(context.remember(element), state));
    }

    public void recordSpawned(Element element) {
        checkOpen();
        executed.record(new CreateAction(context.getReference(element), ElementState.capture(element)));
    }

    public void recordDestroyed(Element element) {
        checkOpen();
        executed.record(new DestroyAction(context.getReference(element), ElementState.capture(element)));
    }

    private void checkOpen() {
        if (closed) {
            throw new IllegalStateException("Transaction is already committed or closed");
        }
    }

    @Override
    public TransactionResult commit(@Nullable Component description) throws ChangeException {
        checkOpen();
        try {
            performPending();
        } catch (ChangeException | RuntimeException e) {
            revertIfPossible();
            throw e;
        }
        return finish(description);
    }

    private void performPending() throws ChangeException {
        List<Action> checkedActions = new ArrayList<>();
        for (Action action : pending.getActions()) {
            checkedActions.add(action.check(context));
        }
        for (Action action : checkedActions) {
            action.perform(context, executed);
        }
    }

    private TransactionResult finish(@Nullable Component description) {
        // Listeners must not be able to cause a revert of changes which are already in the history
        closed = true;
        eas.historyManager().removeOpenTransaction(this);
        PlatformPlayer player = context.player();
        TransactionResult result = new TransactionResultImpl(eas.getPropertyTypeRegistry(), executed, description);
        if (parent != null) {
            parent.executed.record(executed);
        } else if (player != null) {
            if (addToHistory && result.hasChanges()) {
                eas.historyManager().getHistory(player).push(new HistoryEntry(executed.getActions(), result.getDescription()));
            }
            for (Action action : executed.getActions()) {
                if (action instanceof DestroyAction) {
                    continue;
                }
                Element element = action.reference().getElement();
                if (element != null) {
                    eas.eventDispatcher().dispatchCommitElement(player, element);
                }
            }
        }
        return result;
    }

    @Override
    public void revert() throws ChangeException {
        checkOpen();
        pending.clear();

        ChangeException failure = null;
        for (Action action : executed.getActions().reversed()) {
            try {
                revert(action);
            } catch (ChangeException e) {
                failure = e;
            }
        }
        if (failure != null) {
            throw failure;
        }
    }

    private void revert(Action action) throws ChangeException {
        try (TransactionImpl transaction = new TransactionImpl(eas, null, false, this)) {
            transaction.add(action.reverse());
            transaction.commit();
            // A restored element has a new reference
            executed.remove(action.reference());
            executed.removeAll(transaction.executed);
        }
    }

    void onElementReplaced(ElementReference reference, ElementReference replacement, Element element) {
        context.forget(reference);
        pending.replaceReference(reference, replacement, element);
        executed.replaceReference(reference, replacement, element);
    }

    private void revertIfPossible() {
        try {
            revert();
        } catch (ChangeException ignored) {
            // The changes which couldn't be reverted are still part of the transaction
        }
    }

    @Override
    public void close() {
        if (!closed) {
            revertIfPossible();
            // Keep track of what is left
            finish(null);
        }
    }
}
