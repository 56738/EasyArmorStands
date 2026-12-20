package me.m56738.easyarmorstands.api.property.type;

import me.m56738.easyarmorstands.platform.api.color.RGBColor;
import me.m56738.easyarmorstands.platform.api.entity.Display.Billboard;
import me.m56738.easyarmorstands.platform.api.entity.Display.Brightness;
import org.joml.Quaternionfc;
import org.joml.Vector3fc;
import org.jspecify.annotations.NullMarked;

import java.util.Optional;

import static me.m56738.easyarmorstands.api.EasyArmorStands.key;

@NullMarked
public final class DisplayPropertyTypes {
    public static final PropertyType<Billboard> BILLBOARD = PropertyType.of(key("display/billboard"));
    public static final PropertyType<Float> BOX_HEIGHT = PropertyType.of(key("display/box/height"));
    public static final PropertyType<Float> BOX_WIDTH = PropertyType.of(key("display/box/width"));
    public static final PropertyType<Optional<Brightness>> BRIGHTNESS = PropertyType.of(key("display/brightness"));
    public static final PropertyType<Quaternionfc> LEFT_ROTATION = PropertyType.of(key("display/left_rotation"));
    public static final PropertyType<Quaternionfc> RIGHT_ROTATION = PropertyType.of(key("display/right_rotation"));
    public static final PropertyType<Vector3fc> SCALE = PropertyType.of(key("display/scale"));
    public static final PropertyType<Vector3fc> TRANSLATION = PropertyType.of(key("display/translation"));
    public static final PropertyType<Optional<RGBColor>> GLOW_COLOR = PropertyType.of(key("display/glowing/color"));
    public static final PropertyType<Float> VIEW_RANGE = PropertyType.of(key("display/view_range"));
    public static final PropertyType<Integer> INTERPOLATION_DURATION = PropertyType.of(key("display/interpolation_duration"));
    public static final PropertyType<Integer> TELEPORT_DURATION = PropertyType.of(key("display/teleport_duration"));

    private DisplayPropertyTypes() {
    }
}
