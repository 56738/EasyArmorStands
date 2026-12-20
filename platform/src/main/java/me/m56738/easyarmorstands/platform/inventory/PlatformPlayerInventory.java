package me.m56738.easyarmorstands.platform.inventory;

import java.util.HashMap;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;

public interface PlatformPlayerInventory extends PlatformInventory {
    HashMap<Integer, ItemStack> addItem(ItemStack... items);

    PlatformItemStack getItemInMainHand();

    PlatformItemStack getItemInOffHand();

    void setItemInMainHand(ItemStack item);

    void setHeldItemSlot(int i);
}
