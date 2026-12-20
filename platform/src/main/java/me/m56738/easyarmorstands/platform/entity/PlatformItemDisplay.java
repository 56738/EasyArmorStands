package me.m56738.easyarmorstands.platform.entity;

import me.m56738.easyarmorstands.platform.api.entity.ItemDisplay;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemStack;

public interface PlatformItemDisplay extends PlatformDisplay, ItemDisplay {
    PlatformItemStack getItemStack();

    void setItemStack(ItemStack item);

    ItemDisplayTransform getItemDisplayTransform();

    void setItemDisplayTransform(ItemDisplayTransform transform);
}
