package me.m56738.easyarmorstands.platform.paper.entity;

import me.m56738.easyarmorstands.platform.api.entity.EntityType;
import me.m56738.easyarmorstands.platform.entity.PlatformEntityType;
import net.kyori.adventure.key.Key;

public interface PaperEntityType extends PlatformEntityType {
    static PaperEntityType fromNative(org.bukkit.entity.EntityType type) {
        return new PaperEntityTypeImpl(type);
    }

    org.bukkit.entity.EntityType getNative();

    static org.bukkit.entity.EntityType toNative(EntityType type) {
        return ((PaperEntityType) type).getNative();
    }

    @Override
    default Key key() {
        return getNative().key();
    }

    @Override
    default String translationKey() {
        return getNative().translationKey();
    }
}
