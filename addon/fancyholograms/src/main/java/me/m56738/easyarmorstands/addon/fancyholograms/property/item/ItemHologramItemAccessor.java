package me.m56738.easyarmorstands.addon.fancyholograms.property.item;

import de.oliver.fancyholograms.api.data.ItemHologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.paper.api.PaperPlatformAdapter;

public class ItemHologramItemAccessor implements ValueAccessor<ItemStack> {
    private final PaperPlatformAdapter adapter;
    private final Hologram hologram;
    private final ItemHologramData data;

    public ItemHologramItemAccessor(PaperPlatformAdapter adapter, Hologram hologram, ItemHologramData data) {
        this.adapter = adapter;
        this.hologram = hologram;
        this.data = data;
    }

    @Override
    public ItemStack getValue() {
        return adapter.fromNative(data.getItemStack());
    }

    @Override
    public void setValue(ItemStack value) {
        data.setItemStack(adapter.toNative(value));
        hologram.forceUpdate();
        hologram.refreshForViewersInWorld();
    }
}
