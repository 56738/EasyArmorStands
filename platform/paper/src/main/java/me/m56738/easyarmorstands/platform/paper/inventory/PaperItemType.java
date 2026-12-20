package me.m56738.easyarmorstands.platform.paper.inventory;

import me.m56738.easyarmorstands.platform.api.inventory.ItemType;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemType;
import net.kyori.adventure.key.Key;

public interface PaperItemType extends PlatformItemType {
    static PaperItemType fromNative(org.bukkit.inventory.ItemType type) {
        return new PaperItemTypeImpl(type);
    }

    org.bukkit.inventory.ItemType getNative();

    static org.bukkit.inventory.ItemType toNative(ItemType type) {
        return ((PaperItemType) type).getNative();
    }

    @Override
    default Key key() {
        return getNative().key();
    }

    @Override
    default PaperItemStack createItemStack(int amount) {
        return new PaperItemStackImpl(getNative().createItemStack(amount));
    }
}
