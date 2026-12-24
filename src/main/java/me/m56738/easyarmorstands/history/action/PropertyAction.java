package me.m56738.easyarmorstands.history.action;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementReference;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.Transaction;
import me.m56738.easyarmorstands.api.property.TransactionFactory;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.event.EventDispatcher;
import me.m56738.easyarmorstands.history.EntityReplacementListener;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.UUID;

public class PropertyAction<T> implements Action {
    private final ElementAccessChecker accessChecker;
    private final EventDispatcher eventDispatcher;
    private final TransactionFactory transactionFactory;
    private final ElementReference elementReference;
    private final PropertyType<T> propertyType;
    private final PropertyTypeDefinition<T> propertyDefinition;
    private final T oldValue;
    private final T newValue;

    PropertyAction(ElementAccessChecker accessChecker, EventDispatcher eventDispatcher, TransactionFactory transactionFactory, ElementReference elementReference, PropertyType<T> propertyType, PropertyTypeDefinition<T> propertyDefinition, T oldValue, T newValue) {
        this.accessChecker = accessChecker;
        this.eventDispatcher = eventDispatcher;
        this.transactionFactory = transactionFactory;
        this.elementReference = elementReference;
        this.propertyType = propertyType;
        this.propertyDefinition = propertyDefinition;
        this.oldValue = oldValue;
        this.newValue = newValue;
    }

    @Override
    public boolean execute(PlatformPlayer player) {
        return tryChange(newValue, player);
    }

    @Override
    public boolean undo(PlatformPlayer player) {
        return tryChange(oldValue, player);
    }

    private boolean tryChange(T value, PlatformPlayer player) {
        Element element = elementReference.getElement();
        if (element == null) {
            return false;
        }
        Property<T> property = element.getProperties().getOrNull(propertyType);
        if (property == null) {
            return false;
        }
        try (Transaction transaction = transactionFactory.beginUnchecked()) {
            accessChecker.checkChangeProperty(player, element, property, value);
            transaction.set(property, value);
            transaction.commit();
        } catch (ValueChangeException e) {
            return false;
        }
        eventDispatcher.dispatchCommitElement(player, element);
        return true;
    }

    @Override
    public Component describe() {
        return Message.component("easyarmorstands.history.changed-property",
                propertyDefinition.getName().colorIfAbsent(NamedTextColor.WHITE),
                propertyDefinition.getFormatter().format(oldValue).colorIfAbsent(NamedTextColor.WHITE),
                propertyDefinition.getFormatter().format(newValue).colorIfAbsent(NamedTextColor.WHITE));
    }

    @Override
    public void onEntityReplaced(UUID oldId, UUID newId) {
        if (elementReference instanceof EntityReplacementListener listener) {
            listener.onEntityReplaced(oldId, newId);
        }
    }
}
