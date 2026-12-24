package me.m56738.easyarmorstands.history.action;

import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import net.kyori.adventure.text.Component;

import java.util.List;
import java.util.UUID;

public class CompositeAction implements Action {
    private final Action[] actions;
    private final Component description;

    public CompositeAction(List<? extends Action> actions, Component description) {
        this.description = description;
        this.actions = actions.toArray(new Action[0]);
    }

    @Override
    public boolean execute(PlatformPlayer player) {
        boolean ok = true;
        for (Action action : actions) {
            ok &= action.execute(player);
        }
        return ok;
    }

    @Override
    public boolean undo(PlatformPlayer player) {
        boolean ok = true;
        for (int i = actions.length - 1; i >= 0; i--) {
            ok &= actions[i].undo(player);
        }
        return ok;
    }

    @Override
    public Component describe() {
        return description;
    }

    @Override
    public void onEntityReplaced(UUID oldId, UUID newId) {
        for (Action action : actions) {
            action.onEntityReplaced(oldId, newId);
        }
    }
}
