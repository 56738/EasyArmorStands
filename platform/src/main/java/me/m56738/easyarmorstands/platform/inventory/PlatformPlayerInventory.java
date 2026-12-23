package me.m56738.easyarmorstands.platform.inventory;

import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;

import java.util.HashMap;

public interface PlatformPlayerInventory extends PlatformInventory {
    HashMap<Integer, ItemStack> addItem(ItemStack... items);

    PlatformItemStack getItemInMainHand();

    void setItemInMainHand(ItemStack item);

    void setHeldItemSlot(int i);
}
