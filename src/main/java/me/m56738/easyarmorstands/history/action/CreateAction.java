package me.m56738.easyarmorstands.history.action;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementReference;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.api.transaction.ElementAlreadyExistsException;
import me.m56738.easyarmorstands.history.ActionContext;
import me.m56738.easyarmorstands.history.ElementState;
import me.m56738.easyarmorstands.history.TransactionRecorder;
import org.jspecify.annotations.Nullable;

public record CreateAction(ElementReference reference, ElementState state) implements Action {
    @Override
    public @Nullable Action merge(Action next) {
        return switch (next) {
            case PropertyAction change -> new CreateAction(change.reference(), state.withChanges(change.changes()));
            case DestroyAction _ -> null;
            case ReplaceAction replace -> replace.create();
            // Something else destroyed it in between
            case CreateAction create -> create;
        };
    }

    @Override
    public CreateAction check(ActionContext context) throws ChangeException {
        if (reference.getElement() != null) {
            // A previous attempt to destroy it failed
            throw new ElementAlreadyExistsException();
        }
        return checkSpawn(context);
    }

    CreateAction checkSpawn(ActionContext context) throws ChangeException {
        // Listeners may modify the properties
        ElementState modified = state.copy();
        context.checkSpawn(modified.type(), modified.properties());
        return new CreateAction(reference, modified);
    }

    @Override
    public void perform(ActionContext context, TransactionRecorder recorder) throws ChangeException {
        boolean copyEntity = context.canCopyEntity();
        Element element = state.spawn(context.player(), copyEntity);
        ElementState spawnedState = new ElementState(state.type(), new PropertyMap(element.getProperties()), copyEntity ? state.snapshot() : null);
        ElementReference spawnedReference = context.replaceReference(reference, element);
        recorder.recordSpawned(reference, element, new CreateAction(spawnedReference, spawnedState));
    }

    @Override
    public DestroyAction reverse() {
        return new DestroyAction(reference, state);
    }

    @Override
    public CreateAction withReference(ElementReference replacement) {
        return new CreateAction(replacement, state);
    }
}
