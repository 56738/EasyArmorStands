package me.m56738.easyarmorstands.neoforge.api.event;

import me.m56738.easyarmorstands.api.menu.MenuBuilder;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public class SpawnMenuOpenEvent extends PlayerEvent {
    private final MenuBuilder menuBuilder;

    public SpawnMenuOpenEvent(Player player, MenuBuilder menuBuilder) {
        super(player);
        this.menuBuilder = menuBuilder;
    }

    public MenuBuilder getMenuBuilder() {
        return menuBuilder;
    }
}
