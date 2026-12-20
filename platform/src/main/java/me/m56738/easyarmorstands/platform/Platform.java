package me.m56738.easyarmorstands.platform;

import me.m56738.easyarmorstands.platform.api.entity.Pose;
import me.m56738.easyarmorstands.platform.block.PlatformBlockData;
import me.m56738.easyarmorstands.platform.dialog.DialogFactory;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformEntityType;
import me.m56738.easyarmorstands.platform.event.EventBus;
import me.m56738.easyarmorstands.platform.inventory.InventoryFactory;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemType;
import me.m56738.easyarmorstands.platform.scheduler.Scheduler;
import me.m56738.easyarmorstands.platform.world.PlatformWorld;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.UUID;

public interface Platform {
    static Key key(@KeyPattern.Value String value) {
        return Key.key("easyarmorstands", "platform/" + value);
    }

    String getName();

    String getVersion();

    String getGameVersion();

    EventBus getEventBus();

    Scheduler getScheduler();

    PlatformEntityType getEntityType(Key key);

    Iterable<PlatformEntityType> getEntityTypes();

    PlatformItemType getItemType(Key key);

    @Nullable PlatformWorld getWorld(Key key);

    @Nullable PlatformEntity getEntity(UUID uniqueId);

    void checkMainThread();

    PlatformBlockData parseBlockData(String input) throws IllegalArgumentException;

    Collection<Pose> getValidMannequinPoses();

    DialogFactory getDialogFactory();

    InventoryFactory getInventoryFactory();
}
