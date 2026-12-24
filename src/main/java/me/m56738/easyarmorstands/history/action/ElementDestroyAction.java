package me.m56738.easyarmorstands.history.action;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ReferenceFactory;
import me.m56738.easyarmorstands.api.property.PropertyContainerFactory;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.history.HistoryManager;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import net.kyori.adventure.text.Component;

public class ElementDestroyAction extends ElementPresenceAction {
    ElementDestroyAction(ReferenceFactory referenceFactory, HistoryManager historyManager, ElementAccessChecker accessChecker, PropertyContainerFactory propertyContainerFactory, Element element) {
        super(referenceFactory, historyManager, accessChecker, propertyContainerFactory, element);
    }

    @Override
    public boolean execute(PlatformPlayer player) {
        return destroy(player);
    }

    @Override
    public boolean undo(PlatformPlayer player) {
        return create(player);
    }

    @Override
    public Component describe() {
        return Message.component("easyarmorstands.history.destroy-element", getType().getDisplayName());
    }
}
