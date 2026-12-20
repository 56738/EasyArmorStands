package me.m56738.easyarmorstands.platform.inventory;

import me.m56738.easyarmorstands.platform.api.inventory.ItemType;
import net.kyori.adventure.key.Keyed;

public interface PlatformItemType extends ItemType, Keyed {
    PlatformItemStack createItemStack(int amount);

    default PlatformItemStack createItemStack() {
        return createItemStack(1);
    }
}
