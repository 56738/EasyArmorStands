package me.m56738.easyarmorstands.platform.world;

import me.m56738.easyarmorstands.platform.api.entity.EntityType;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.api.world.World;
import me.m56738.easyarmorstands.platform.block.PlatformBlock;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import net.kyori.adventure.key.Keyed;

import java.util.Collection;
import java.util.function.Consumer;

public interface PlatformWorld extends World, Keyed {
    Iterable<PlatformEntity> getEntities();

    PlatformEntity spawn(Location location, EntityType type, Consumer<PlatformEntity> configurer);

    PlatformChunk getChunkAt(Location location);

    Collection<PlatformEntity> getNearbyEntities(Location location, double dx, double dy, double dz);

    PlatformBlock getBlock(Location location);
}
