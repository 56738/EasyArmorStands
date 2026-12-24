package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.history.action.Action;
import me.m56738.easyarmorstands.history.action.CompositeAction;
import me.m56738.easyarmorstands.history.action.ElementPresenceAction;
import org.jspecify.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.List;
import java.util.UUID;

public class History {
    private final ArrayDeque<Action> past = new ArrayDeque<>();
    private final ArrayDeque<Action> future = new ArrayDeque<>();

    public ArrayDeque<Action> getPast() {
        return past;
    }

    public void push(Action action) {
        past.push(action);
        future.clear();
        while (past.size() > 100) {
            past.removeLast();
        }
    }

    /**
     * Adds an entry for elements which were spawned or destroyed together.
     */
    public void push(List<? extends ElementPresenceAction> actions) {
        if (actions.size() == 1) {
            push(actions.getFirst());
        } else if (actions.size() > 1) {
            push(new CompositeAction(actions, ElementPresenceAction.describe(actions)));
        }
    }

    public @Nullable Action takeUndoAction() {
        Action action = past.poll();
        if (action != null) {
            future.push(action);
        }
        return action;
    }

    public @Nullable Action takeRedoAction() {
        Action action = future.poll();
        if (action != null) {
            past.push(action);
        }
        return action;
    }

    public void onEntityReplaced(UUID oldId, UUID newId) {
        for (Action action : past) {
            action.onEntityReplaced(oldId, newId);
        }
        for (Action action : future) {
            action.onEntityReplaced(oldId, newId);
        }
    }
}
