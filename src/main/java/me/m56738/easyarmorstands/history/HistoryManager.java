package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementReference;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

public class HistoryManager {
    private final Map<UUID, History> history = new HashMap<>();
    private final Set<TransactionImpl> openTransactions = Collections.newSetFromMap(new WeakHashMap<>());

    public History getHistory(PlatformPlayer player) {
        if (!player.isOnline()) {
            return new History();
        }
        return history.computeIfAbsent(player.uniqueId(), _ -> new History());
    }

    public void remove(PlatformPlayer player) {
        history.remove(player.uniqueId());
    }

    void addOpenTransaction(TransactionImpl transaction) {
        openTransactions.add(transaction);
    }

    void removeOpenTransaction(TransactionImpl transaction) {
        openTransactions.remove(transaction);
    }

    /**
     * Called when an element was destroyed and replaced by a copy. For example, a copied entity has a different UUID.
     */
    void onElementReplaced(ElementReference reference, ElementReference replacement, Element element) {
        for (History history : history.values()) {
            history.onElementReplaced(reference, replacement);
        }
        for (TransactionImpl transaction : openTransactions) {
            transaction.onElementReplaced(reference, replacement, element);
        }
    }
}
