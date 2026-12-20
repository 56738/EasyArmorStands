package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.api.element.ReferenceProvider;
import me.m56738.easyarmorstands.api.property.type.PropertyFormatter;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.event.EventDispatcher;
import me.m56738.easyarmorstands.history.action.ActionFactory;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HistoryManager {
    private final ActionFactory actionFactory;
    private final Map<UUID, History> history = new HashMap<>();

    public HistoryManager(ReferenceProvider referenceProvider, ElementAccessChecker accessChecker, EventDispatcher eventDispatcher, PropertyFormatter propertyFormatter) {
        this.actionFactory = new ActionFactory(referenceProvider, this, accessChecker, eventDispatcher, propertyFormatter);
    }

    public ActionFactory getActionFactory() {
        return actionFactory;
    }

    public History getHistory(PlatformPlayer player) {
        if (!player.isOnline()) {
            return new History(actionFactory);
        }
        return history.computeIfAbsent(player.uniqueId(), _ -> new History(actionFactory));
    }

    public void remove(PlatformPlayer player) {
        history.remove(player.uniqueId());
    }

    public void onEntityReplaced(@NotNull UUID oldId, @NotNull UUID newId) {
        for (History history : history.values()) {
            history.onEntityReplaced(oldId, newId);
        }
    }
}
