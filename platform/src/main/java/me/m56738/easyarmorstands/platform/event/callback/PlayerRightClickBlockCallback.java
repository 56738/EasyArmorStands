package me.m56738.easyarmorstands.platform.event.callback;

import me.m56738.easyarmorstands.platform.api.block.Block;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;

public interface PlayerRightClickBlockCallback {
    boolean onPlayerRightClickBlock(PlatformPlayer player, Block block);
}
