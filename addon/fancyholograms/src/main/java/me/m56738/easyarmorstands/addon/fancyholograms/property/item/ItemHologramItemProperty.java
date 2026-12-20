package me.m56738.easyarmorstands.addon.fancyholograms.property.item;

import de.oliver.fancyholograms.api.data.ItemHologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.ItemDisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.paper.api.PaperNativeAdapter;

public class ItemHologramItemProperty implements Property<ItemStack> {
    private final PaperNativeAdapter adapter;
    private final Hologram hologram;
    private final ItemHologramData data;

    public ItemHologramItemProperty(PaperNativeAdapter adapter, Hologram hologram, ItemHologramData data) {
        this.adapter = adapter;
        this.hologram = hologram;
        this.data = data;
    }

    @Override
    public PropertyType<ItemStack> getType() {
        return ItemDisplayPropertyTypes.ITEM;
    }

    @Override
    public ItemStack getValue() {
        return adapter.fromNative(data.getItemStack());
    }

    @Override
    public boolean setValue(ItemStack value) {
        data.setItemStack(adapter.toNative(value));
        hologram.forceUpdate();
        hologram.refreshForViewersInWorld();
        return true;
    }
}
