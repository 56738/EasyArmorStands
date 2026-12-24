package me.m56738.easyarmorstands.neoforge.api.event;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.menu.MenuBuilder;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public class ElementMenuOpenEvent extends PlayerEvent {
    private final Element element;
    private final MenuBuilder menuBuilder;

    public ElementMenuOpenEvent(Player player, Element element, MenuBuilder menuBuilder) {
        super(player);
        this.element = element;
        this.menuBuilder = menuBuilder;
    }

    public Element getElement() {
        return element;
    }

    public MenuBuilder getMenuBuilder() {
        return menuBuilder;
    }
}
