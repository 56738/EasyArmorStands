package me.m56738.easyarmorstands.addon.fancyholograms.property.block;

import de.oliver.fancyholograms.api.data.BlockHologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.platform.api.block.BlockData;
import me.m56738.easyarmorstands.platform.paper.api.PaperPlatformAdapter;

public class BlockHologramBlockAccessor implements ValueAccessor<BlockData> {
    private final PaperPlatformAdapter adapter;
    private final Hologram hologram;
    private final BlockHologramData data;

    public BlockHologramBlockAccessor(PaperPlatformAdapter adapter, Hologram hologram, BlockHologramData data) {
        this.adapter = adapter;
        this.hologram = hologram;
        this.data = data;
    }

    @Override
    public BlockData getValue() {
        return adapter.fromNative(data.getBlock().createBlockData());
    }

    @Override
    public void setValue(BlockData value) {
        data.setBlock(adapter.toNative(value).getMaterial());
        hologram.forceUpdate();
        hologram.refreshForViewersInWorld();
    }
}
