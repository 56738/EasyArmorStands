package me.m56738.easyarmorstands.platform.paper.world;

import me.m56738.easyarmorstands.platform.world.PlatformChunk;

public interface PaperChunk extends PlatformChunk {
    static PaperChunk fromNative(org.bukkit.Chunk chunk) {
        return new PaperChunkImpl(chunk);
    }

    org.bukkit.Chunk getNative();

    static org.bukkit.Chunk toNative(PlatformChunk chunk) {
        return ((PaperChunk) chunk).getNative();
    }
}
