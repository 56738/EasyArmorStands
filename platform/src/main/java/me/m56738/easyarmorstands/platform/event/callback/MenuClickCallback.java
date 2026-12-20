package me.m56738.easyarmorstands.platform.event.callback;

import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.inventory.PlatformInventory;

public interface MenuClickCallback {
    boolean onClick(PlatformPlayer player, PlatformInventory inventory, int slot, ClickOptions click);

    interface ClickOptions {
        boolean left();

        boolean right();

        boolean shift();
    }
}
