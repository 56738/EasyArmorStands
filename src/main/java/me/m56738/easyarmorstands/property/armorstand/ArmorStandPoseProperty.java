package me.m56738.easyarmorstands.property.armorstand;

import me.m56738.easyarmorstands.api.ArmorStandPart;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.ArmorStandPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.platform.api.util.Rotations;
import me.m56738.easyarmorstands.platform.entity.PlatformArmorStand;
import org.jetbrains.annotations.NotNull;

public class ArmorStandPoseProperty implements Property<Rotations> {
    private final PlatformArmorStand entity;
    private final ArmorStandPart part;
    private final PropertyType<Rotations> type;

    public ArmorStandPoseProperty(PlatformArmorStand entity, ArmorStandPart part) {
        this.entity = entity;
        this.part = part;
        this.type = ArmorStandPropertyTypes.POSE.get(part);
    }

    @Override
    public @NotNull PropertyType<Rotations> getType() {
        return type;
    }

    @Override
    public @NotNull Rotations getValue() {
        return getPose(entity, part);
    }

    @Override
    public boolean setValue(@NotNull Rotations value) {
        setPose(entity, part, value);
        return true;
    }

    public static Rotations getPose(PlatformArmorStand entity, ArmorStandPart part) {
        return switch (part) {
            case HEAD -> entity.getHeadPose();
            case BODY -> entity.getBodyPose();
            case LEFT_ARM -> entity.getLeftArmPose();
            case RIGHT_ARM -> entity.getRightArmPose();
            case LEFT_LEG -> entity.getLeftLegPose();
            case RIGHT_LEG -> entity.getRightLegPose();
        };
    }

    public static void setPose(PlatformArmorStand entity, ArmorStandPart part, Rotations pose) {
        switch (part) {
            case HEAD -> entity.setHeadPose(pose);
            case BODY -> entity.setBodyPose(pose);
            case LEFT_ARM -> entity.setLeftArmPose(pose);
            case RIGHT_ARM -> entity.setRightArmPose(pose);
            case LEFT_LEG -> entity.setLeftLegPose(pose);
            case RIGHT_LEG -> entity.setRightLegPose(pose);
        }
    }
}
