package me.m56738.easyarmorstands.platform.paper.inventory;

import me.m56738.easyarmorstands.platform.inventory.InventoryHandler;
import org.bukkit.inventory.Inventory;

record PaperInventoryHolderWrapper(InventoryHandler handler) implements org.bukkit.inventory.InventoryHolder {
    @Override
    public Inventory getInventory() {
        return PaperInventory.toNative(handler.getInventory());
    }
}
