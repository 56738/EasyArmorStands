package me.m56738.easyarmorstands.property.display.item;

import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.entity.PlatformItemDisplay;

public class ItemDisplayItemAccessor implements ValueAccessor<ItemStack> {
    private final PlatformItemDisplay entity;

    public ItemDisplayItemAccessor(PlatformItemDisplay entity) {
        this.entity = entity;
    }

    @Override
    public ItemStack getValue() {
        return entity.getItemStack();
    }

    @Override
    public void setValue(ItemStack value) {
        entity.setItemStack(value);
    }
}
