package me.m56738.easyarmorstands.paper.api.event;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.menu.MenuBuilder;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class ElementMenuOpenEvent extends PlayerEvent {
    private static final HandlerList handlerList = new HandlerList();
    private final Element element;
    private final MenuBuilder menuBuilder;

    public ElementMenuOpenEvent(Player player, Element element, MenuBuilder menuBuilder) {
        super(player);
        this.element = element;
        this.menuBuilder = menuBuilder;
    }

    public static HandlerList getHandlerList() {
        return handlerList;
    }

    @Override
    public HandlerList getHandlers() {
        return handlerList;
    }

    public Element getElement() {
        return element;
    }

    public MenuBuilder getMenuBuilder() {
        return menuBuilder;
    }
}
