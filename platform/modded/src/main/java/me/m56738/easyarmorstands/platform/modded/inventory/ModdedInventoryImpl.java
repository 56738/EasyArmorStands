package me.m56738.easyarmorstands.platform.modded.inventory;

import me.m56738.easyarmorstands.platform.inventory.InventoryHandler;
import me.m56738.easyarmorstands.platform.modded.ModdedPlatform;
import net.kyori.adventure.text.Component;
import net.minecraft.world.Container;

record ModdedInventoryImpl(
        ModdedPlatform platform,
        InventoryHandler handler,
        Component title,
        Container container) implements ModdedInventory {
    @Override
    public ModdedPlatform getPlatform() {
        return platform;
    }

    @Override
    public InventoryHandler getHandler() {
        return handler;
    }

    @Override
    public Component getTitle() {
        return title;
    }

    @Override
    public Container getNative() {
        return container;
    }
}
