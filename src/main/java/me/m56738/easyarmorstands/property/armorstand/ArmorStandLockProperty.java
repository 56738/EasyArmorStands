package me.m56738.easyarmorstands.property.armorstand;

import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.ArmorStandPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.platform.api.entity.ArmorStand;
import me.m56738.easyarmorstands.platform.api.inventory.EquipmentSlot;
import me.m56738.easyarmorstands.platform.entity.PlatformArmorStand;
import org.jetbrains.annotations.NotNull;

public class ArmorStandLockProperty implements Property<Boolean> {
    private final PlatformArmorStand entity;

    public ArmorStandLockProperty(PlatformArmorStand entity) {
        this.entity = entity;
    }

    @Override
    public @NotNull PropertyType<Boolean> getType() {
        return ArmorStandPropertyTypes.LOCK;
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
    public boolean setValue(@NotNull Boolean value) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            for (ArmorStand.LockType type : ArmorStand.LockType.values()) {
                if (value) {
                    entity.addEquipmentLock(slot, type);
                } else {
                    entity.removeEquipmentLock(slot, type);
                }
            }
        }
        return true;
    }
}
