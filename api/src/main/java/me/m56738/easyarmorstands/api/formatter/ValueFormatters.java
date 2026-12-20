package me.m56738.easyarmorstands.api.formatter;

import me.m56738.easyarmorstands.platform.api.block.BlockData;
import me.m56738.easyarmorstands.platform.api.color.ARGBColor;
import me.m56738.easyarmorstands.platform.api.color.RGBColor;
import me.m56738.easyarmorstands.platform.api.entity.Pose;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.api.profile.Profile;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.api.util.Rotations;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Quaternionfc;
import org.joml.Vector3fc;

import java.util.Optional;

/**
 * The formatters EasyArmorStands uses for its own property types.
 */
@ApiStatus.NonExtendable
public interface ValueFormatters {
    /**
     * Formats values using {@link String#valueOf(Object)}.
     */
    <T> ValueFormatter<T> string();

    ValueFormatter<Component> component();

    /**
     * Formats booleans as enabled/disabled.
     */
    ValueFormatter<Boolean> toggle();

    /**
     * Formats booleans as visible/invisible.
     */
    ValueFormatter<Boolean> visibility();

    ValueFormatter<Boolean> bool(Component trueName, Component falseName);

    /**
     * Formats numbers using a {@link java.text.DecimalFormat} pattern.
     */
    <T extends Number> ValueFormatter<T> number(String pattern);

    /**
     * Formats an empty optional as "none".
     */
    <T> ValueFormatter<Optional<T>> optional(ValueFormatter<T> formatter);

    <T> ValueFormatter<Optional<T>> optional(ValueFormatter<T> formatter, Component fallback);

    ValueFormatter<Location> location();

    ValueFormatter<Rotations> rotations();

    ValueFormatter<Vector3fc> vector();

    ValueFormatter<Quaternionfc> quaternion();

    ValueFormatter<RGBColor> rgbColor();

    /**
     * Formats colors, using a fallback for fully transparent colors.
     */
    ValueFormatter<ARGBColor> argbColor(Component transparentFallback);

    ValueFormatter<ItemStack> itemStack();

    ValueFormatter<BlockData> blockData();

    ValueFormatter<Profile> profile();

    ValueFormatter<Pose> pose();
}
