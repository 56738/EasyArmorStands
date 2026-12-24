package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.api.element.EntityElement;
import me.m56738.easyarmorstands.api.element.EntityElementReference;
import me.m56738.easyarmorstands.api.element.EntityElementType;
import me.m56738.easyarmorstands.platform.Platform;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.entity.Entity;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.world.PlatformWorld;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.Nullable;
import org.joml.Vector3dc;

import java.util.UUID;

public class EntityElementReferenceImpl<E extends Entity> implements EntityElementReference<E> {
    private final Platform platform;
    private final EntityElementType<E> type;
    private final Key worldKey;
    private final Vector3dc position;
    private final UUID id;

    public EntityElementReferenceImpl(Platform platform, EntityElementType<E> type, PlatformEntity entity) {
        Location location = entity.location();
        this.platform = platform;
        this.type = type;
        this.worldKey = PlatformTypes.internal(location.world()).key();
        this.position = location.position();
        this.id = entity.uniqueId();
    }

    @Override
    public @Nullable EntityElement<E> getElement() {
        // Load chunk at the expected position
        PlatformWorld world = platform.getWorld(worldKey);
        if (world != null) {
            world.getChunkAt(Location.of(world, position));
        }

        PlatformEntity entity = platform.getEntity(id);
        if (entity == null) {
            return null;
        }

        if (!entity.type().equals(type.getEntityType())) {
            return null;
        }

        return type.getElement(type.getEntityClass().cast(entity));
    }

    @Override
    public UUID getId() {
        return id;
    }

    // The position is only used to find it
    @Override
    public boolean equals(Object o) {
        return o instanceof EntityElementReference<?> other && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
