package me.m56738.easyarmorstands.platform.entity;

import me.m56738.easyarmorstands.platform.api.block.BlockData;
import me.m56738.easyarmorstands.platform.block.PlatformBlockData;

public interface PlatformBlockDisplay extends PlatformDisplay {
    PlatformBlockData getBlock();

    void setBlock(BlockData data);
}
