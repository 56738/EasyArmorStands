package me.m56738.easyarmorstands.api.property.type;

import me.m56738.easyarmorstands.api.ArmorStandPart;
import me.m56738.easyarmorstands.api.ArmorStandSize;
import me.m56738.easyarmorstands.platform.api.util.Rotations;
import org.jspecify.annotations.NullMarked;

import java.util.Locale;

import static me.m56738.easyarmorstands.api.EasyArmorStands.key;

@SuppressWarnings("PatternValidation")
@NullMarked
public final class ArmorStandPropertyTypes {
    public static final PropertyType<Boolean> ARMS = PropertyType.of(key("armor_stand/arms"));
    public static final PropertyType<Boolean> BASE_PLATE = PropertyType.of(key("armor_stand/base_plate"));
    public static final PropertyType<Boolean> CAN_TICK = PropertyType.of(key("armor_stand/can_tick"));
    public static final PropertyType<Boolean> GRAVITY = PropertyType.of(key("armor_stand/gravity"));
    public static final PropertyType<Boolean> INVULNERABLE = PropertyType.of(key("armor_stand/invulnerable"));
    public static final PropertyType<Boolean> LOCK = PropertyType.of(key("armor_stand/lock"));
    public static final PropertyType<Boolean> MARKER = PropertyType.of(key("armor_stand/marker"));
    public static final KeyedPropertyType<ArmorStandPart, Rotations> POSE = new EnumKeyedPropertyType<>(ArmorStandPart.class,
            part -> PropertyType.of(key("armor_stand/pose/" + part.name().toLowerCase(Locale.ROOT))));
    public static final PropertyType<ArmorStandSize> SIZE = PropertyType.of(key("armor_stand/size"));

    private ArmorStandPropertyTypes() {
    }
}
