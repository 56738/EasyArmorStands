package me.m56738.easyarmorstands.platform.event.callback;

import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;

public interface PlayerRightClickEntityCallback {
    boolean onPlayerRightClickEntity(PlatformPlayer player, PlatformEntity entity);
}
