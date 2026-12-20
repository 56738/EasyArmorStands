package me.m56738.easyarmorstands.platform.event.callback;

import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;

public interface PlayerLeftClickEntityCallback {
    boolean onPlayerLeftClickEntity(PlatformPlayer player, PlatformEntity entity);
}
