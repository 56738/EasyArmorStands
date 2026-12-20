package me.m56738.easyarmorstands.api.property.type;

import me.m56738.easyarmorstands.api.SkinPart;
import me.m56738.easyarmorstands.platform.api.entity.Pose;
import me.m56738.easyarmorstands.platform.api.profile.Profile;
import me.m56738.easyarmorstands.platform.api.util.MainHand;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;

import java.util.Locale;
import java.util.Optional;

import static me.m56738.easyarmorstands.api.EasyArmorStands.key;

@SuppressWarnings("PatternValidation")
@NullMarked
public final class MannequinPropertyTypes {
    public static final PropertyType<MainHand> MAIN_HAND = PropertyType.of(key("mannequin/main_hand"));
    public static final PropertyType<Profile> PROFILE = PropertyType.of(key("mannequin/profile"));
    public static final PropertyType<Boolean> IMMOVABLE = PropertyType.of(key("mannequin/immovable"));
    public static final PropertyType<Optional<Component>> DESCRIPTION = PropertyType.of(key("mannequin/description"));
    public static final PropertyType<Pose> POSE = PropertyType.of(key("mannequin/pose"));
    public static final KeyedPropertyType<SkinPart, Boolean> SKIN_PART_VISIBLE = new EnumKeyedPropertyType<>(SkinPart.class,
            part -> PropertyType.of(key("mannequin/part/" + part.name().toLowerCase(Locale.ROOT) + "/visible")));

    private MannequinPropertyTypes() {
    }
}
