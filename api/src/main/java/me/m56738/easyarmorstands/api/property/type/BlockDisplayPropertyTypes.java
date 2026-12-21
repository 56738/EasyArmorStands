package me.m56738.easyarmorstands.api.property.type;

import me.m56738.easyarmorstands.platform.api.block.BlockData;

import static me.m56738.easyarmorstands.api.EasyArmorStands.key;

public final class BlockDisplayPropertyTypes {
    public static final PropertyType<BlockData> BLOCK = PropertyType.of(key("block_display/block"));

    private BlockDisplayPropertyTypes() {
    }
}
