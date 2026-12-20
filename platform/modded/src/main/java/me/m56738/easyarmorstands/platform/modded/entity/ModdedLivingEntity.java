package me.m56738.easyarmorstands.platform.modded.entity;

import me.m56738.easyarmorstands.platform.api.inventory.EquipmentSlot;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.entity.PlatformLivingEntity;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemStack;
import me.m56738.easyarmorstands.platform.modded.ModdedAdapter;
import me.m56738.easyarmorstands.platform.modded.ModdedPlatform;
import me.m56738.easyarmorstands.platform.modded.inventory.ModdedItemStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.Mannequin;
import org.joml.Vector3d;

public interface ModdedLivingEntity extends PlatformLivingEntity, ModdedEntity {
    @Override
    net.minecraft.world.entity.LivingEntity getNative();

    static ModdedLivingEntity fromNative(ModdedPlatform platform, net.minecraft.world.entity.LivingEntity entity) {
        return switch (entity) {
            case ServerPlayer e -> ModdedPlayer.fromNative(platform, e);
            case ArmorStand e -> ModdedArmorStand.fromNative(platform, e);
            case Mannequin e -> ModdedMannequin.fromNative(platform, e);
            case Mob e -> ModdedMob.fromNative(platform, e);
            default -> new ModdedLivingEntityImpl(platform, entity);
        };
    }

    static net.minecraft.world.entity.LivingEntity toNative(PlatformLivingEntity entity) {
        return ((ModdedLivingEntity) entity).getNative();
    }

    @Override
    default float yaw() {
        return getNative().getYHeadRot();
    }

    @Override
    default Location eyeLocation() {
        net.minecraft.world.entity.Entity entity = getNative();
        Vector3d position = new Vector3d(entity.getX(), entity.getEyeY(), entity.getZ());
        return Location.of(world(), position, yaw(), pitch());
    }

    @Override
    default boolean hasEquipmentSlot(EquipmentSlot slot) {
        return getNative().canUseSlot(ModdedAdapter.toNative(slot));
    }

    @Override
    default PlatformItemStack getEquipment(EquipmentSlot slot) {
        return ModdedItemStack.fromNative(getPlatform(), getNative().getItemBySlot(ModdedAdapter.toNative(slot)));
    }

    @Override
    default void setEquipment(EquipmentSlot slot, ItemStack item) {
        getNative().setItemSlot(ModdedAdapter.toNative(slot), ModdedItemStack.toNative(item));
    }

    @Override
    default boolean hasScaleAttribute() {
        return getNative().getAttribute(Attributes.SCALE) != null;
    }

    @Override
    default double getScaleAttribute() {
        AttributeInstance attribute = getNative().getAttribute(Attributes.SCALE);
        if (attribute != null) {
            return attribute.getBaseValue();
        } else {
            return 1;
        }
    }

    @Override
    default void setScaleAttribute(double value) {
        AttributeInstance attribute = getNative().getAttribute(Attributes.SCALE);
        if (attribute != null) {
            attribute.setBaseValue(value);
        }
    }
}
