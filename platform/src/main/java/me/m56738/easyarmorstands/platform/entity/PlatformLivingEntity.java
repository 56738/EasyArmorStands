package me.m56738.easyarmorstands.platform.entity;

import me.m56738.easyarmorstands.platform.api.inventory.EquipmentSlot;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemStack;

public interface PlatformLivingEntity extends PlatformEntity {
    Location eyeLocation();

    boolean hasEquipmentSlot(EquipmentSlot slot);

    PlatformItemStack getEquipment(EquipmentSlot slot);

    void setEquipment(EquipmentSlot slot, ItemStack item);

    boolean hasScaleAttribute();

    double getScaleAttribute();

    void setScaleAttribute(double value);
}
