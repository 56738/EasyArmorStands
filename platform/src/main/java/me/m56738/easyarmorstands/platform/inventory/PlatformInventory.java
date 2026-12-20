package me.m56738.easyarmorstands.platform.inventory;

import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

public interface PlatformInventory {
    @Nullable PlatformInventoryHolder getHolder();

    int getSize();

    PlatformItemStack getItem(int i);

    void setItem(int i, @Nullable ItemStack item);

    void clear(int i);
}
