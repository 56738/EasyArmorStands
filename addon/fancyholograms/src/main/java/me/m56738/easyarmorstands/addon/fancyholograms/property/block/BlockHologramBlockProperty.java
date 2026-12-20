package me.m56738.easyarmorstands.addon.fancyholograms.property.block;

import de.oliver.fancyholograms.api.data.BlockHologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.BlockDisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.platform.api.block.BlockData;
import me.m56738.easyarmorstands.platform.paper.api.PaperNativeAdapter;

public class BlockHologramBlockProperty implements Property<BlockData> {
    private final PaperNativeAdapter adapter;
    private final Hologram hologram;
    private final BlockHologramData data;

    public BlockHologramBlockProperty(PaperNativeAdapter adapter, Hologram hologram, BlockHologramData data) {
        this.adapter = adapter;
        this.hologram = hologram;
        this.data = data;
    }

    @Override
    public PropertyType<BlockData> getType() {
        return BlockDisplayPropertyTypes.BLOCK;
    }

    @Override
    public BlockData getValue() {
        return adapter.fromNative(data.getBlock().createBlockData());
    }

    @Override
    public boolean setValue(BlockData value) {
        data.setBlock(adapter.toNative(value).getMaterial());
        hologram.forceUpdate();
        hologram.refreshForViewersInWorld();
        return true;
    }
}
