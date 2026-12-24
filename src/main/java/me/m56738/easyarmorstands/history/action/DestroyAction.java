package me.m56738.easyarmorstands.history.action;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementReference;
import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.api.transaction.ElementNotFoundException;
import me.m56738.easyarmorstands.history.ActionContext;
import me.m56738.easyarmorstands.history.ElementContext;
import me.m56738.easyarmorstands.history.ElementState;
import me.m56738.easyarmorstands.history.PropertyChanges;
import me.m56738.easyarmorstands.history.TransactionRecorder;

public record DestroyAction(ElementReference reference, ElementState state) implements Action {
    DestroyAction withChanges(PropertyChanges changes) {
        return new DestroyAction(reference, state.withChanges(changes));
    }

    @Override
    public Action merge(Action next) {
        return switch (next) {
            case CreateAction create -> new ReplaceAction(this, create);
            case ReplaceAction replace -> new ReplaceAction(this, replace.create());
            // It may have been created again by something else, but the original state is the one to restore
            case PropertyAction _, DestroyAction _ -> this;
        };
    }

    @Override
    public DestroyAction check(ActionContext context) throws ChangeException {
        Element element = context.getElement(reference);
        context.checkDestroy(element);
        if (!element.isValid()) {
            throw new ElementNotFoundException();
        }
        return this;
    }

    @Override
    public void perform(ActionContext context, TransactionRecorder recorder) throws ChangeException {
        Element element = context.getElement(reference);
        // It may have changed since this action was created
        Action performed = new DestroyAction(context.getReference(element), ElementState.capture(element));
        element.destroy(new ElementContext.Destroy(context.player()));
        recorder.record(performed);
    }

    @Override
    public CreateAction reverse() {
        return new CreateAction(reference, state);
    }

    @Override
    public DestroyAction withReference(ElementReference replacement) {
        return new DestroyAction(replacement, state);
    }
}
