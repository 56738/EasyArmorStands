package me.m56738.easyarmorstands.api.property.type;

import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;

import static me.m56738.easyarmorstands.api.EasyArmorStands.key;

public final class ItemFramePropertyTypes {
    public static final PropertyType<ItemStack> ITEM = PropertyType.of(key("item_frame/item"));
    public static final PropertyType<Boolean> FIXED = PropertyType.of(key("item_frame/fixed"));

    private ItemFramePropertyTypes() {
    }
}
