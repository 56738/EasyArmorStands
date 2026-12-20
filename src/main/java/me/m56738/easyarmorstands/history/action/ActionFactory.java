package me.m56738.easyarmorstands.history.action;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ReferenceProvider;
import me.m56738.easyarmorstands.api.property.type.PropertyFormatter;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.event.EventDispatcher;
import me.m56738.easyarmorstands.history.HistoryManager;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ActionFactory {
    private final ReferenceProvider referenceProvider;
    private final HistoryManager historyManager;
    private final ElementAccessChecker accessChecker;
    private final EventDispatcher eventDispatcher;
    private final PropertyFormatter propertyFormatter;

    public ActionFactory(ReferenceProvider referenceProvider, HistoryManager historyManager, ElementAccessChecker accessChecker, EventDispatcher eventDispatcher, PropertyFormatter propertyFormatter) {
        this.referenceProvider = referenceProvider;
        this.historyManager = historyManager;
        this.accessChecker = accessChecker;
        this.eventDispatcher = eventDispatcher;
        this.propertyFormatter = propertyFormatter;
    }

    public ElementCreateAction create(Element element) {
        return new ElementCreateAction(referenceProvider, historyManager, accessChecker, element);
    }

    public ElementDestroyAction destroy(Element element) {
        return new ElementDestroyAction(referenceProvider, historyManager, accessChecker, element);
    }

    public <T> PropertyAction<T> changeProperty(Element element, PropertyType<T> type, T oldValue, T newValue) {
        return new PropertyAction<>(accessChecker, eventDispatcher, propertyFormatter, element.getReference(referenceProvider), type, oldValue, newValue);
    }
}
