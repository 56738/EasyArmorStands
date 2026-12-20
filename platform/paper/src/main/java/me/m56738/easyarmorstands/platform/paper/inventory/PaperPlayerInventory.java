package me.m56738.easyarmorstands.platform.paper.inventory;

import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemStack;
import me.m56738.easyarmorstands.platform.inventory.PlatformPlayerInventory;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public interface PaperPlayerInventory extends PlatformPlayerInventory, PaperInventory {
    static PaperPlayerInventory fromNative(org.bukkit.inventory.PlayerInventory inventory) {
        return new PaperPlayerInventoryImpl(inventory);
    }

    org.bukkit.inventory.PlayerInventory getNative();

    static org.bukkit.inventory.PlayerInventory toNative(PlatformPlayerInventory inventory) {
        return ((PaperPlayerInventory) inventory).getNative();
    }

    @Override
    default HashMap<Integer, ItemStack> addItem(ItemStack... items) {
        return new HashMap<>(getNative().addItem(Arrays.stream(items)
                        .map(PaperItemStack::toNative)
                        .toArray(org.bukkit.inventory.ItemStack[]::new))
                .entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> PaperItemStack.fromNative(e.getValue()))));
    }

    @Override
    default PlatformItemStack getItemInMainHand() {
        return PaperItemStack.fromNative(getNative().getItemInMainHand());
    }

    @Override
    default PlatformItemStack getItemInOffHand() {
        return PaperItemStack.fromNative(getNative().getItemInOffHand());
    }

    @Override
    default void setItemInMainHand(ItemStack item) {
        getNative().setItemInMainHand(PaperItemStack.toNative(item));
    }

    @Override
    default void setHeldItemSlot(int i) {
        getNative().setHeldItemSlot(i);
    }
}
