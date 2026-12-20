package me.m56738.easyarmorstands.property.display.item;

import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.ItemDisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.entity.PlatformItemDisplay;
import org.jetbrains.annotations.NotNull;

public class ItemDisplayItemProperty implements Property<ItemStack> {
    private final PlatformItemDisplay entity;

    public ItemDisplayItemProperty(PlatformItemDisplay entity) {
        this.entity = entity;
    }

    @Override
    public @NotNull PropertyType<ItemStack> getType() {
        return ItemDisplayPropertyTypes.ITEM;
    }

    @Override
    public @NotNull ItemStack getValue() {
        return entity.getItemStack();
    }

    @Override
    public boolean setValue(@NotNull ItemStack value) {
        entity.setItemStack(value);
        return true;
    }
}
