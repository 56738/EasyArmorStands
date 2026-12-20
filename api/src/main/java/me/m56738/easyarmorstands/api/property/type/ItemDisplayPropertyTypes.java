package me.m56738.easyarmorstands.api.property.type;

import me.m56738.easyarmorstands.platform.api.entity.ItemDisplay.ItemDisplayTransform;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;

import static me.m56738.easyarmorstands.api.EasyArmorStands.key;

@NullMarked
public final class ItemDisplayPropertyTypes {
    public static final PropertyType<ItemStack> ITEM = PropertyType.of(key("item_display/item"));
    public static final PropertyType<ItemDisplayTransform> TRANSFORM = PropertyType.of(key("item_display/transform"));

    private ItemDisplayPropertyTypes() {
    }
}
