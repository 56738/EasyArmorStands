package me.m56738.easyarmorstands.platform.paper.inventory;

import me.m56738.easyarmorstands.platform.inventory.PlatformInventory;
import me.m56738.easyarmorstands.platform.inventory.PlatformInventoryHolder;
import org.jspecify.annotations.Nullable;

public interface PaperInventoryHolder extends PlatformInventoryHolder {
    static PlatformInventoryHolder fromNative(org.bukkit.inventory.InventoryHolder holder) {
        if (holder instanceof PaperInventoryHolderWrapper(PlatformInventoryHolder wrapped)) {
            return wrapped;
        }
        return new PaperInventoryHolderImpl(holder);
    }

    static @Nullable PlatformInventoryHolder fromNativeNullable(org.bukkit.inventory.@Nullable InventoryHolder holder) {
        if (holder == null) {
            return null;
        }
        return PaperInventoryHolder.fromNative(holder);
    }

    org.bukkit.inventory.InventoryHolder getNative();

    static org.bukkit.inventory.InventoryHolder toNative(PlatformInventoryHolder holder) {
        if (holder instanceof PaperInventoryHolder paperInventoryHolder) {
            return paperInventoryHolder.getNative();
        } else {
            return new PaperInventoryHolderWrapper(holder);
        }
    }

    @Override
    default PlatformInventory getInventory() {
        return PaperInventory.fromNative(getNative().getInventory());
    }
}
