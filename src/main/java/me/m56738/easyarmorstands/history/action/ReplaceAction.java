package me.m56738.easyarmorstands.history.action;

import me.m56738.easyarmorstands.api.element.ElementReference;
import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.history.ActionContext;
import me.m56738.easyarmorstands.history.TransactionRecorder;

/**
 * An element was destroyed and a new one with the same reference was created. For example, it may have the same name.
 */
public record ReplaceAction(DestroyAction destroy, CreateAction create) implements Action {
    @Override
    public ElementReference reference() {
        return create.reference();
    }

    @Override
    public Action merge(Action next) {
        return create.merge(next) instanceof CreateAction combined ? new ReplaceAction(destroy, combined) : destroy;
    }

    @Override
    public Action check(ActionContext context) throws ChangeException {
        // The old one still exists at this point
        return new ReplaceAction(destroy.check(context), create.checkSpawn(context));
    }

    @Override
    public void perform(ActionContext context, TransactionRecorder recorder) throws ChangeException {
        destroy.perform(context, recorder);
        create.perform(context, recorder);
    }

    @Override
    public Action reverse() {
        return new ReplaceAction(create.reverse(), destroy.reverse());
    }

    @Override
    public Action withReference(ElementReference replacement) {
        return new ReplaceAction(destroy.withReference(replacement), create.withReference(replacement));
    }
}
