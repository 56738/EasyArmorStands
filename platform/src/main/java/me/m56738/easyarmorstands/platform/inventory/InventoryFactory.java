package me.m56738.easyarmorstands.platform.inventory;

import net.kyori.adventure.text.Component;

public interface InventoryFactory {
    PlatformInventory createInventory(InventoryHandler handler, Component title, int size);
}
