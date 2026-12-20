package me.m56738.easyarmorstands.api.property.type;

import me.m56738.easyarmorstands.platform.api.color.ARGBColor;
import me.m56738.easyarmorstands.platform.api.entity.TextDisplay.TextAlignment;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;

import java.util.Optional;

import static me.m56738.easyarmorstands.api.EasyArmorStands.key;

@NullMarked
public final class TextDisplayPropertyTypes {
    public static final PropertyType<TextAlignment> ALIGNMENT = PropertyType.of(key("text_display/alignment"));
    public static final PropertyType<Optional<ARGBColor>> BACKGROUND = PropertyType.of(key("text_display/background"));
    public static final PropertyType<Integer> LINE_WIDTH = PropertyType.of(key("text_display/line_width"));
    public static final PropertyType<Boolean> SEE_THROUGH = PropertyType.of(key("text_display/see_through"));
    public static final PropertyType<Boolean> SHADOW = PropertyType.of(key("text_display/shadow"));
    public static final PropertyType<Component> TEXT = PropertyType.of(key("text_display/text"));

    private TextDisplayPropertyTypes() {
    }
}
