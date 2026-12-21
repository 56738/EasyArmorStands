package me.m56738.easyarmorstands.paper.api.event;

import me.m56738.easyarmorstands.api.element.Element;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerCommitElementEvent extends PlayerEvent {
    private static final HandlerList handlerList = new HandlerList();
    private final Element element;

    public PlayerCommitElementEvent(Player player, Element element) {
        super(player);
        this.element = element;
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
}
