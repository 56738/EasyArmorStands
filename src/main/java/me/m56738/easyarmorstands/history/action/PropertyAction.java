package me.m56738.easyarmorstands.history.action;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementReference;
import me.m56738.easyarmorstands.api.property.PropertyBatch;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.Transaction;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import me.m56738.easyarmorstands.history.EntityReplacementListener;
import me.m56738.easyarmorstands.history.TransactionFactoryImpl;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.format.NamedTextColor;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * Changes to the properties of one element. Either all of them are performed or none.
 */
public class PropertyAction implements Action {
    private final TransactionFactoryImpl transactionFactory;
    private final ElementReference elementReference;
    private final List<Change<?>> changes;
    private final @Nullable Component description;

    PropertyAction(TransactionFactoryImpl transactionFactory, ElementReference elementReference, List<Change<?>> changes, @Nullable Component description) {
        this.transactionFactory = transactionFactory;
        this.elementReference = elementReference;
        this.changes = List.copyOf(changes);
        this.description = description;
    }

    @Override
    public boolean execute(PlatformPlayer player) {
        return perform(player, (batch, properties) -> {
            for (Change<?> change : changes) {
                change.execute(batch, properties);
            }
        });
    }

    @Override
    public boolean undo(PlatformPlayer player) {
        return perform(player, (batch, properties) -> {
            for (Change<?> change : changes.reversed()) {
                change.undo(batch, properties);
            }
        });
    }

    private boolean perform(PlatformPlayer player, Operation operation) {
        Element element = elementReference.getElement();
        if (element == null) {
            return false;
        }
        PropertyContainer properties = element.getProperties();
        for (Change<?> change : changes) {
            if (properties.getOrNull(change.type()) == null) {
                return false;
            }
        }
        try (Transaction transaction = transactionFactory.beginWithoutHistory(player)) {
            transaction.batch(batch -> operation.perform(batch, properties));
            transaction.commit();
        } catch (ValueChangeException e) {
            return false;
        }
        return true;
    }

    @Override
    public Component describe() {
        if (description != null) {
            return description;
        }
        return Component.join(
                JoinConfiguration.separator(Component.text(", ", NamedTextColor.DARK_GRAY)),
                changes.stream().map(Change::describe).toList());
    }

    @Override
    public void onEntityReplaced(UUID oldId, UUID newId) {
        if (elementReference instanceof EntityReplacementListener listener) {
            listener.onEntityReplaced(oldId, newId);
        }
    }

    private interface Operation {
        void perform(PropertyBatch batch, PropertyContainer properties);
    }

    public record Change<T>(PropertyType<T> type, PropertyTypeDefinition<T> definition, T oldValue, T newValue) {
        private void execute(PropertyBatch batch, PropertyContainer properties) {
            batch.set(properties.get(type), newValue);
        }

        private void undo(PropertyBatch batch, PropertyContainer properties) {
            batch.set(properties.get(type), oldValue);
        }

        private Component describe() {
            return Message.component("easyarmorstands.history.changed-property",
                    definition.getName().colorIfAbsent(NamedTextColor.WHITE),
                    definition.getFormatter().format(oldValue).colorIfAbsent(NamedTextColor.WHITE),
                    definition.getFormatter().format(newValue).colorIfAbsent(NamedTextColor.WHITE));
        }
    }
}
