package me.m56738.easyarmorstands.platform.entity;

import me.m56738.easyarmorstands.platform.api.entity.Entity;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemStack;
import me.m56738.easyarmorstands.platform.world.PlatformWorld;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

import java.util.Set;
import java.util.UUID;

public interface PlatformEntity extends Entity {
    PlatformWorld world();

    Location location();

    PlatformEntityType type();

    PlatformEntity copy(Location location);

    int id();

    UUID uniqueId();

    boolean isValid();

    double width();

    double height();

    void remove();

    boolean isGlowing();

    void setGlowing(boolean glowing);

    boolean teleport(Location location);

    void setFallDistance(float distance);

    Set<String> getScoreboardTags();

    boolean addScoreboardTag(String tag);

    boolean removeScoreboardTag(String tag);

    @Nullable PlatformEntitySnapshot createSnapshot();

    PlatformItemStack getPickItemStack();

    @Nullable String getCustomDataString(Key key);

    void setCustomDataString(Key key, String value);

    void removeCustomData(Key key);

    boolean isSilent();

    void setSilent(boolean silent);

    @Nullable Component getCustomName();

    void setCustomName(@Nullable Component customName);

    boolean isCustomNameVisible();

    void setCustomNameVisible(boolean visible);

    boolean isPersistent();
}
