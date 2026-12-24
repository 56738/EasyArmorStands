package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.api.element.ElementReference;
import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.history.action.Action;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import net.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HistoryEntry {
    private final List<Action> actions;
    private final Component description;

    public HistoryEntry(List<Action> actions, Component description) {
        this.actions = new ArrayList<>(actions);
        this.description = description;
    }

    public List<Action> actions() {
        return Collections.unmodifiableList(actions);
    }

    public Component description() {
        return description;
    }

    public void execute(TransactionFactoryImpl transactionFactory, PlatformPlayer player) throws ChangeException {
        perform(transactionFactory, player, actions);
    }

    public void undo(TransactionFactoryImpl transactionFactory, PlatformPlayer player) throws ChangeException {
        perform(transactionFactory, player, actions.reversed().stream().map(Action::reverse).toList());
    }

    private static void perform(TransactionFactoryImpl transactionFactory, PlatformPlayer player, List<Action> actions) throws ChangeException {
        try (TransactionImpl transaction = transactionFactory.beginUntracked(player)) {
            for (Action action : actions) {
                transaction.add(action);
            }
            transaction.commit();
        }
    }

    void onElementReplaced(ElementReference reference, ElementReference replacement) {
        actions.replaceAll(action -> action.reference().equals(reference) ? action.withReference(replacement) : action);
    }
}
