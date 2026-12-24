package me.m56738.easyarmorstands.history.action;

import me.m56738.easyarmorstands.api.element.ElementReference;
import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.history.ActionContext;
import me.m56738.easyarmorstands.history.TransactionRecorder;
import org.jspecify.annotations.Nullable;

/**
 * Everything a transaction does to one element.
 */
public sealed interface Action permits CreateAction, DestroyAction, PropertyAction, ReplaceAction {
    ElementReference reference();

    /**
     * @return The action to perform, which only contains effective changes and may have been modified by listeners.
     */
    Action check(ActionContext context) throws ChangeException;

    /**
     * If it fails, the parts which were already performed are recorded.
     */
    void perform(ActionContext context, TransactionRecorder recorder) throws ChangeException;

    Action reverse();

    /**
     * @return Null if nothing is left.
     */
    @Nullable Action merge(Action next);

    Action withReference(ElementReference replacement);
}
