package me.m56738.easyarmorstands.property.armorstand;

import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.platform.api.entity.ArmorStand;
import me.m56738.easyarmorstands.platform.api.inventory.EquipmentSlot;
import me.m56738.easyarmorstands.platform.entity.PlatformArmorStand;
import org.jetbrains.annotations.NotNull;

public class ArmorStandLockAccessor implements ValueAccessor<Boolean> {
    private final PlatformArmorStand entity;

    public ArmorStandLockAccessor(PlatformArmorStand entity) {
        this.entity = entity;
    }

    @Override
    public @NotNull Boolean getValue() {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            for (ArmorStand.LockType type : ArmorStand.LockType.values()) {
                if (entity.hasEquipmentLock(slot, type)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void setValue(@NotNull Boolean value) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            for (ArmorStand.LockType type : ArmorStand.LockType.values()) {
                if (value) {
                    entity.addEquipmentLock(slot, type);
                } else {
                    entity.removeEquipmentLock(slot, type);
                }
            }
        }
    }
}
