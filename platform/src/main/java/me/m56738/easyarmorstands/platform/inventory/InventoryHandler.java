package me.m56738.easyarmorstands.platform.inventory;

import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;

public interface InventoryHandler {
    PlatformInventory getInventory();

    /**
     * Called when a player clicks a slot of this handler's inventory, or outside the inventory window (negative slot).
     * The platform has already prevented vanilla from handling the click.
     */
    void handleClick(PlatformPlayer player, int slot, ClickOptions options);
}
