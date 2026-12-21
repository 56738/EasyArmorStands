package me.m56738.easyarmorstands.history.action;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ReferenceFactory;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.event.EventDispatcher;
import me.m56738.easyarmorstands.history.HistoryManager;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;

public class ActionFactory {
    private final ReferenceFactory referenceFactory;
    private final HistoryManager historyManager;
    private final ElementAccessChecker accessChecker;
    private final EventDispatcher eventDispatcher;
    private final PropertyTypeRegistryImpl propertyTypeRegistry;

    public ActionFactory(ReferenceFactory referenceFactory, HistoryManager historyManager, ElementAccessChecker accessChecker, EventDispatcher eventDispatcher, PropertyTypeRegistryImpl propertyTypeRegistry) {
        this.referenceFactory = referenceFactory;
        this.historyManager = historyManager;
        this.accessChecker = accessChecker;
        this.eventDispatcher = eventDispatcher;
        this.propertyTypeRegistry = propertyTypeRegistry;
    }

    public ElementCreateAction create(Element element) {
        return new ElementCreateAction(referenceFactory, historyManager, accessChecker, element);
    }

    public ElementDestroyAction destroy(Element element) {
        return new ElementDestroyAction(referenceFactory, historyManager, accessChecker, element);
    }

    public <T> PropertyAction<T> changeProperty(Element element, PropertyType<T> type, T oldValue, T newValue) {
        return new PropertyAction<>(accessChecker, eventDispatcher, propertyTypeRegistry, element.getReference(referenceFactory), type, oldValue, newValue);
    }
}
