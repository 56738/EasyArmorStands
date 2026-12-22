package me.m56738.easyarmorstands.platform.paper.inventory;

import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.inventory.InventoryFactory;
import me.m56738.easyarmorstands.platform.inventory.InventoryHandler;
import me.m56738.easyarmorstands.platform.inventory.PlatformInventory;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemStack;
import org.jspecify.annotations.Nullable;

public interface PaperInventory extends PlatformInventory {
    static PaperInventory fromNative(org.bukkit.inventory.Inventory inventory) {
        return new PaperInventoryImpl(inventory);
    }

    org.bukkit.inventory.Inventory getNative();

    static org.bukkit.inventory.Inventory toNative(PlatformInventory inventory) {
        return ((PaperInventory) inventory).getNative();
    }

    /**
     * The handler passed to {@link InventoryFactory#createInventory}, or null if the inventory wasn't created by it.
     */
    default @Nullable InventoryHandler getHandler() {
        if (getNative().getHolder(false) instanceof PaperInventoryHolderWrapper(InventoryHandler handler)) {
            return handler;
        }
        return null;
    }

    @Override
    default int getSize() {
        return getNative().getSize();
    }

    @Override
    default PlatformItemStack getItem(int i) {
        return PaperItemStack.fromNative(getNative().getItem(i));
    }

    @Override
    default void setItem(int i, @Nullable ItemStack item) {
        getNative().setItem(i, PaperItemStack.toNative(item));
    }

    @Override
    default void clear(int i) {
        getNative().clear(i);
    }
}
