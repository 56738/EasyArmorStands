package me.m56738.easyarmorstands.platform.block;

import me.m56738.easyarmorstands.platform.api.block.Block;

public interface PlatformBlock extends Block {
    int blockLight();

    int skyLight();

    PlatformBlockData getBlockData();
}
