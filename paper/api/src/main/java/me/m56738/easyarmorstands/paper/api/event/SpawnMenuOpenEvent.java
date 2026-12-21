package me.m56738.easyarmorstands.paper.api.event;

import me.m56738.easyarmorstands.api.menu.MenuBuilder;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class SpawnMenuOpenEvent extends PlayerEvent {
    private static final HandlerList handlerList = new HandlerList();
    private final MenuBuilder menuBuilder;

    public SpawnMenuOpenEvent(Player player, MenuBuilder menuBuilder) {
        super(player);
        this.menuBuilder = menuBuilder;
    }

    public static HandlerList getHandlerList() {
        return handlerList;
    }

    @Override
    public HandlerList getHandlers() {
        return handlerList;
    }

    public MenuBuilder getMenuBuilder() {
        return menuBuilder;
    }
}
