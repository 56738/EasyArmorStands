package me.m56738.easyarmorstands.history.action;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ReferenceProvider;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.history.HistoryManager;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.entity.Player;
import net.kyori.adventure.text.Component;

public class ElementDestroyAction extends ElementPresenceAction {
    ElementDestroyAction(ReferenceProvider referenceProvider, HistoryManager historyManager, ElementAccessChecker accessChecker, Element element) {
        super(referenceProvider, historyManager, accessChecker, element);
    }

    @Override
    public boolean execute(Player player) {
        return destroy(player);
    }

    @Override
    public boolean undo(Player player) {
        return create(player);
    }

    @Override
    public Component describe() {
        return Message.component("easyarmorstands.history.destroy-element", getType().getDisplayName());
    }
}
