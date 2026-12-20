package me.m56738.easyarmorstands.property.entity;

import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.platform.api.inventory.EquipmentSlot;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.entity.PlatformLivingEntity;
import org.jetbrains.annotations.NotNull;

public class EntityEquipmentAccessor implements ValueAccessor<ItemStack> {
    private final PlatformLivingEntity entity;
    private final EquipmentSlot slot;

    public EntityEquipmentAccessor(PlatformLivingEntity entity, EquipmentSlot slot) {
        this.entity = entity;
        this.slot = slot;
    }

    @Override
    public @NotNull ItemStack getValue() {
        return entity.getEquipment(slot);
    }

    @Override
    public void setValue(@NotNull ItemStack value) {
        entity.setEquipment(slot, value);
    }
}
