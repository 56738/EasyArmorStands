package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.api.element.EntityElement;
import me.m56738.easyarmorstands.api.element.EntityElementReference;
import me.m56738.easyarmorstands.api.element.EntityElementType;
import me.m56738.easyarmorstands.history.EntityReplacementListener;
import me.m56738.easyarmorstands.platform.Platform;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.entity.Entity;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.world.PlatformWorld;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3dc;

import java.util.UUID;

public class EntityElementReferenceImpl<E extends Entity> implements EntityElementReference<E>, EntityReplacementListener {
    private final Platform platform;
    private final EntityElementType<E> type;
    private final Key worldKey;
    private final Vector3dc position;
    private UUID id;

    public EntityElementReferenceImpl(Platform platform, EntityElementType<E> type, PlatformEntity entity) {
        Location location = entity.location();
        this.platform = platform;
        this.type = type;
        this.worldKey = PlatformTypes.internal(location.world()).key();
        this.position = location.position();
        this.id = entity.uniqueId();
    }

    @Override
    public @NotNull EntityElementType<E> getType() {
        return type;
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
    public void onEntityReplaced(@NotNull UUID oldId, @NotNull UUID newId) {
        if (id.equals(oldId)) {
            id = newId;
        }
    }

    @Override
    public @NotNull UUID getId() {
        return id;
    }
}
