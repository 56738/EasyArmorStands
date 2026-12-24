package me.m56738.easyarmorstands.history.action;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementReference;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.api.transaction.PropertyNotSupportedException;
import me.m56738.easyarmorstands.history.ActionContext;
import me.m56738.easyarmorstands.history.PropertyChange;
import me.m56738.easyarmorstands.history.PropertyChanges;
import me.m56738.easyarmorstands.history.TransactionRecorder;
import me.m56738.easyarmorstands.property.ElementProperty;
import me.m56738.easyarmorstands.property.RootProperty;
import org.jspecify.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

public record PropertyAction(ElementReference reference, PropertyChanges changes) implements Action {
    @Override
    public @Nullable Action merge(Action next) {
        return switch (next) {
            case PropertyAction change -> mergeProperty(change);
            case DestroyAction destroy -> destroy.withChanges(changes.reverse());
            case ReplaceAction replace ->
                    new ReplaceAction(replace.destroy().withChanges(changes.reverse()), replace.create());
            // Something else destroyed it in between
            case CreateAction create -> create;
        };
    }

    private @Nullable Action mergeProperty(PropertyAction change) {
        PropertyChanges combined = changes.merge(change.changes);
        return combined.isEmpty() ? null : new PropertyAction(change.reference, combined);
    }

    @Override
    public Action check(ActionContext context) throws ChangeException {
        Element element = context.getElement(reference);
        Map<PropertyType<?>, PropertyChange<?>> effective = new LinkedHashMap<>();
        for (PropertyChange<?> change : changes.values()) {
            PropertyChange<?> actual = check(context, element, change);
            if (actual.isEffective()) {
                effective.put(actual.type(), actual);
            }
        }
        return new PropertyAction(reference, new PropertyChanges(effective));
    }

    private static <R> PropertyChange<R> check(ActionContext context, Element element, PropertyChange<R> change) throws ChangeException {
        RootProperty<R> root = getRoot(element, change);
        PropertyChange<R> actual = change.startingFrom(root.getValue());
        if (actual.isEffective()) {
            context.checkChangeProperty(root, actual.original(), actual.value());
        }
        return actual;
    }

    @Override
    public void perform(ActionContext context, TransactionRecorder recorder) throws ChangeException {
        Element element = context.getElement(reference);
        for (PropertyChange<?> change : changes.values()) {
            perform(element, change);
            recorder.record(new PropertyAction(context.getReference(element), PropertyChanges.of(change)));
        }
    }

    private static <R> void perform(Element element, PropertyChange<R> change) throws ChangeException {
        getRoot(element, change).setValue(change.value());
    }

    @SuppressWarnings("unchecked")
    private static <R> RootProperty<R> getRoot(Element element, PropertyChange<R> change) throws ChangeException {
        Property<R> property = element.getProperties().getOrNull(change.type());
        if (property == null) {
            throw new PropertyNotSupportedException();
        }
        return ((ElementProperty<R, R>) property).root();
    }

    @Override
    public Action reverse() {
        return new PropertyAction(reference, changes.reverse());
    }

    @Override
    public PropertyAction withReference(ElementReference replacement) {
        return new PropertyAction(replacement, changes);
    }
}
