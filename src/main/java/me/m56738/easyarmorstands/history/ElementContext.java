package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.api.element.ElementDestroyContext;
import me.m56738.easyarmorstands.api.element.ElementSpawnContext;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import org.jspecify.annotations.Nullable;

public final class ElementContext {
    private ElementContext() {
    }

    record Spawn(@Nullable PlatformPlayer player, PropertyMap properties) implements ElementSpawnContext {
        @Override
        public @Nullable PlatformPlayer getPlayer() {
            return player;
        }

        @Override
        public PropertyMap getProperties() {
            return properties;
        }
    }

    public record Destroy(@Nullable PlatformPlayer player) implements ElementDestroyContext {
        @Override
        public @Nullable PlatformPlayer getPlayer() {
            return player;
        }
    }
}
