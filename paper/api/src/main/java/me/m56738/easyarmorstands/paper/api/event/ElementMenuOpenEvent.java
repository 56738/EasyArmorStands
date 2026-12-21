package me.m56738.easyarmorstands.paper.api.event;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.menu.MenuBuilder;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class ElementMenuOpenEvent extends PlayerEvent {
    private static final HandlerList handlerList = new HandlerList();
    private final Element element;
    private final MenuBuilder menuBuilder;
    private final PropertyContainer properties;

    public ElementMenuOpenEvent(Player player, Element element, MenuBuilder menuBuilder, PropertyContainer properties) {
        super(player);
        this.element = element;
        this.menuBuilder = menuBuilder;
        this.properties = properties;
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

    public PropertyContainer getProperties() {
        return properties;
    }
}
