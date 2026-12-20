package me.m56738.easyarmorstands.platform.paper.entity;

import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.entity.PlatformEntitySnapshot;
import me.m56738.easyarmorstands.platform.paper.PaperAdapter;
import org.jspecify.annotations.Nullable;

public interface PaperEntitySnapshot extends PlatformEntitySnapshot {
    static PaperEntitySnapshot fromNative(org.bukkit.entity.EntitySnapshot snapshot) {
        return new PaperEntitySnapshotImpl(snapshot);
    }

    static @Nullable PaperEntitySnapshot ofNullable(org.bukkit.entity.@Nullable EntitySnapshot snapshot) {
        if (snapshot == null) {
            return null;
        }
        return PaperEntitySnapshot.fromNative(snapshot);
    }

    org.bukkit.entity.EntitySnapshot getNative();

    static org.bukkit.entity.EntitySnapshot toNative(PlatformEntitySnapshot snapshot) {
        return ((PaperEntitySnapshot) snapshot).getNative();
    }

    @Override
    default PaperEntity createEntity(Location location) {
        return PaperEntity.fromNative(getNative().createEntity(PaperAdapter.toNative(location)));
    }
}
