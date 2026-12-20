package me.m56738.easyarmorstands.platform.paper.entity;

import me.m56738.easyarmorstands.platform.api.block.BlockData;
import me.m56738.easyarmorstands.platform.block.PlatformBlockData;
import me.m56738.easyarmorstands.platform.entity.PlatformBlockDisplay;
import me.m56738.easyarmorstands.platform.paper.block.PaperBlockData;

public interface PaperBlockDisplay extends PlatformBlockDisplay, PaperDisplay {
    static PaperBlockDisplay fromNative(org.bukkit.entity.BlockDisplay entity) {
        return new PaperBlockDisplayImpl(entity);
    }

    org.bukkit.entity.BlockDisplay getNative();

    static org.bukkit.entity.BlockDisplay toNative(PlatformBlockDisplay entity) {
        return ((PaperBlockDisplay) entity).getNative();
    }

    @Override
    default PlatformBlockData getBlock() {
        return PaperBlockData.fromNative(getNative().getBlock());
    }

    @Override
    default void setBlock(BlockData data) {
        getNative().setBlock(PaperBlockData.toNative(data));
    }
}
