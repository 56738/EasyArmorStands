package me.m56738.easyarmorstands.platform.modded.inventory;

import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.inventory.InventoryFactory;
import me.m56738.easyarmorstands.platform.inventory.InventoryHandler;
import me.m56738.easyarmorstands.platform.inventory.PlatformInventory;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemStack;
import me.m56738.easyarmorstands.platform.modded.ModdedPlatformHolder;
import net.kyori.adventure.text.Component;
import net.minecraft.world.Container;
import org.jspecify.annotations.Nullable;

public interface ModdedInventory extends PlatformInventory, ModdedPlatformHolder {
    Component getTitle();

    Container getNative();

    static Container toNative(PlatformInventory inventory) {
        return ((ModdedInventory) inventory).getNative();
    }

    /**
     * The handler passed to {@link InventoryFactory#createInventory}, or null if the inventory wasn't created by it.
     */
    default @Nullable InventoryHandler getHandler() {
        return null;
    }

    @Override
    default int getSize() {
        return getNative().getContainerSize();
    }

    @Override
    default PlatformItemStack getItem(int i) {
        return ModdedItemStack.fromNative(getPlatform(), getNative().getItem(i));
    }

    @Override
    default void setItem(int i, @Nullable ItemStack item) {
        getNative().setItem(i, ModdedItemStack.toNative(item));
    }

    @Override
    default void clear(int i) {
        getNative().setItem(i, net.minecraft.world.item.ItemStack.EMPTY);
    }
}
