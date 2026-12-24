package me.m56738.easyarmorstands.history.action;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ReferenceFactory;
import me.m56738.easyarmorstands.api.property.PropertyContainerFactory;
import me.m56738.easyarmorstands.api.property.TransactionFactory;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.event.EventDispatcher;
import me.m56738.easyarmorstands.history.HistoryManager;

public class ActionFactory {
    private final ReferenceFactory referenceFactory;
    private final HistoryManager historyManager;
    private final ElementAccessChecker accessChecker;
    private final EventDispatcher eventDispatcher;
    private final PropertyContainerFactory propertyContainerFactory;
    private final TransactionFactory transactionFactory;

    public ActionFactory(ReferenceFactory referenceFactory, HistoryManager historyManager, ElementAccessChecker accessChecker, EventDispatcher eventDispatcher, PropertyContainerFactory propertyContainerFactory, TransactionFactory transactionFactory) {
        this.referenceFactory = referenceFactory;
        this.historyManager = historyManager;
        this.accessChecker = accessChecker;
        this.eventDispatcher = eventDispatcher;
        this.propertyContainerFactory = propertyContainerFactory;
        this.transactionFactory = transactionFactory;
    }

    public ElementCreateAction create(Element element) {
        return new ElementCreateAction(referenceFactory, historyManager, accessChecker, propertyContainerFactory, element);
    }

    public ElementDestroyAction destroy(Element element) {
        return new ElementDestroyAction(referenceFactory, historyManager, accessChecker, propertyContainerFactory, element);
    }

    public <T> PropertyAction<T> changeProperty(Element element, PropertyType<T> type, PropertyTypeDefinition<T> definition, T oldValue, T newValue) {
        return new PropertyAction<>(accessChecker, eventDispatcher, transactionFactory, element.getReference(referenceFactory), type, definition, oldValue, newValue);
    }
}
