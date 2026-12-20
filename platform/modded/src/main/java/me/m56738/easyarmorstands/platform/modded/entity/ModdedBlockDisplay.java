package me.m56738.easyarmorstands.platform.modded.entity;

import me.m56738.easyarmorstands.platform.api.block.BlockData;
import me.m56738.easyarmorstands.platform.block.PlatformBlockData;
import me.m56738.easyarmorstands.platform.entity.PlatformBlockDisplay;
import me.m56738.easyarmorstands.platform.modded.ModdedPlatform;
import me.m56738.easyarmorstands.platform.modded.block.ModdedBlockData;
import net.minecraft.world.entity.Display;

public interface ModdedBlockDisplay extends PlatformBlockDisplay, ModdedDisplay {
    @Override
    Display.BlockDisplay getNative();

    static ModdedBlockDisplay fromNative(ModdedPlatform platform, Display.BlockDisplay entity) {
        return new ModdedBlockDisplayImpl(platform, entity);
    }

    static Display.BlockDisplay toNative(PlatformBlockDisplay display) {
        return ((ModdedBlockDisplay) display).getNative();
    }

    @Override
    default PlatformBlockData getBlock() {
        return ModdedBlockData.fromNative(getPlatform(), getNative().getBlockState());
    }

    @Override
    default void setBlock(BlockData data) {
        getNative().setBlockState(ModdedBlockData.toNative(data));
    }
}
