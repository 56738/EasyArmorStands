package me.m56738.easyarmorstands.api.menu.button;

import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;

public interface MenuIcon {
    static MenuIcon of(ItemStack item) {
        return new MenuIconImpl(item);
    }

    ItemStack asItem();
}
