package me.m56738.easyarmorstands.platform.block;

import me.m56738.easyarmorstands.platform.api.block.BlockData;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemType;

public interface PlatformBlockData extends BlockData {
    String getAsString();

    PlatformItemType getPlacementItemType();
}
