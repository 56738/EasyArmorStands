package me.m56738.easyarmorstands.history.action;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.entity.Player;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

public class ElementCreateAction extends ElementPresenceAction {
    public ElementCreateAction(@NotNull EasyArmorStandsCommon eas, @NotNull Element element) {
        super(eas, element);
    }

    @Override
    public boolean execute(Player player) {
        return create(player);
    }

    @Override
    public boolean undo(Player player) {
        return destroy(player);
    }

    @Override
    public Component describe() {
        return Message.component("easyarmorstands.history.create-element", getType().getDisplayName());
    }
}
