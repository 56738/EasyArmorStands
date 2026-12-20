package me.m56738.easyarmorstands.platform.inventory;

import me.m56738.easyarmorstands.platform.inventory.PlatformInventory;
import me.m56738.easyarmorstands.platform.inventory.PlatformInventoryHolder;
import net.kyori.adventure.text.Component;

public interface InventoryFactory {
    PlatformInventory createInventory(PlatformInventoryHolder holder, Component title, int size);
}
