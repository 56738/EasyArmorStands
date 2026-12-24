package me.m56738.easyarmorstands.history.action;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ReferenceFactory;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.history.HistoryManager;
import me.m56738.easyarmorstands.history.TransactionFactoryImpl;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class ActionFactory {
    private final ReferenceFactory referenceFactory;
    private final HistoryManager historyManager;
    private final ElementAccessChecker accessChecker;
    private final TransactionFactoryImpl transactionFactory;

    public ActionFactory(ReferenceFactory referenceFactory, HistoryManager historyManager, ElementAccessChecker accessChecker, TransactionFactoryImpl transactionFactory) {
        this.referenceFactory = referenceFactory;
        this.historyManager = historyManager;
        this.accessChecker = accessChecker;
        this.transactionFactory = transactionFactory;
    }

    public ElementCreateAction create(Element element) {
        return new ElementCreateAction(referenceFactory, historyManager, accessChecker, element);
    }

    public ElementDestroyAction destroy(Element element) {
        return new ElementDestroyAction(referenceFactory, historyManager, accessChecker, element);
    }

    /**
     * @param description The description of the action, or null to describe the individual changes.
     */
    public PropertyAction changeProperties(Element element, List<PropertyAction.Change<?>> changes, @Nullable Component description) {
        return new PropertyAction(transactionFactory, element.getReference(referenceFactory), changes, description);
    }
}
