package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.api.element.ReferenceFactory;
import me.m56738.easyarmorstands.api.property.PropertyContainerFactory;
import me.m56738.easyarmorstands.api.property.TransactionFactory;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.event.EventDispatcher;
import me.m56738.easyarmorstands.history.action.ActionFactory;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HistoryManager {
    private final ActionFactory actionFactory;
    private final Map<UUID, History> history = new HashMap<>();

    public HistoryManager(ReferenceFactory referenceFactory, ElementAccessChecker accessChecker, EventDispatcher eventDispatcher, PropertyContainerFactory propertyContainerFactory, TransactionFactory transactionFactory) {
        this.actionFactory = new ActionFactory(referenceFactory, this, accessChecker, eventDispatcher, propertyContainerFactory, transactionFactory);
    }

    public ActionFactory getActionFactory() {
        return actionFactory;
    }

    public History getHistory(PlatformPlayer player) {
        if (!player.isOnline()) {
            return new History();
        }
        return history.computeIfAbsent(player.uniqueId(), _ -> new History());
    }

    public void remove(PlatformPlayer player) {
        history.remove(player.uniqueId());
    }

    public void onEntityReplaced(UUID oldId, UUID newId) {
        for (History history : history.values()) {
            history.onEntityReplaced(oldId, newId);
        }
    }
}
