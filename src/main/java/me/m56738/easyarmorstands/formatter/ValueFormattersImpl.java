package me.m56738.easyarmorstands.formatter;

import me.m56738.easyarmorstands.api.formatter.ValueFormatter;
import me.m56738.easyarmorstands.api.formatter.ValueFormatters;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.block.BlockData;
import me.m56738.easyarmorstands.platform.api.color.ARGBColor;
import me.m56738.easyarmorstands.platform.api.color.RGBColor;
import me.m56738.easyarmorstands.platform.api.entity.Pose;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.api.profile.Profile;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.api.util.Rotations;
import net.kyori.adventure.text.Component;
import org.joml.Quaternionfc;
import org.joml.Vector3fc;

import java.util.Locale;
import java.util.Optional;

public class ValueFormattersImpl implements ValueFormatters {
    private final StringFormatter<?> string = new StringFormatter<>();
    private final LocationFormatter location = new LocationFormatter();
    private final RotationsFormatter rotations = new RotationsFormatter();
    private final Vector3fcFormatter vector = new Vector3fcFormatter();
    private final QuaternionfcFormatter quaternion = new QuaternionfcFormatter();
    private final RGBColorFormatter rgbColor = new RGBColorFormatter();
    private final ValueFormatter<BlockData> blockData = new ValueFormatter<>() {
        @Override
        public Component format(BlockData value) {
            return Component.text(formatAsString(value));
        }

        @Override
        public String formatAsString(BlockData value) {
            return PlatformTypes.internal(value).getAsString();
        }
    };

    @Override
    @SuppressWarnings("unchecked")
    public <T> ValueFormatter<T> string() {
        return (ValueFormatter<T>) string;
    }

    @Override
    public ValueFormatter<Component> component() {
        return value -> value;
    }

    @Override
    public ValueFormatter<Boolean> toggle() {
        return BooleanFormatter.toggle();
    }

    @Override
    public ValueFormatter<Boolean> visibility() {
        return BooleanFormatter.visibility();
    }

    @Override
    public ValueFormatter<Boolean> bool(Component trueName, Component falseName) {
        return new BooleanFormatter(trueName, falseName);
    }

    @Override
    public <T extends Number> ValueFormatter<T> number(String pattern) {
        return NumberFormatter.pattern(pattern);
    }

    @Override
    public <T> ValueFormatter<Optional<T>> optional(ValueFormatter<T> formatter) {
        return new OptionalFormatter<>(formatter);
    }

    @Override
    public <T> ValueFormatter<Optional<T>> optional(ValueFormatter<T> formatter, Component fallback) {
        return new OptionalFormatter<>(formatter, fallback);
    }

    @Override
    public ValueFormatter<Location> location() {
        return location;
    }

    @Override
    public ValueFormatter<Rotations> rotations() {
        return rotations;
    }

    @Override
    public ValueFormatter<Vector3fc> vector() {
        return vector;
    }

    @Override
    public ValueFormatter<Quaternionfc> quaternion() {
        return quaternion;
    }

    @Override
    public ValueFormatter<RGBColor> rgbColor() {
        return rgbColor;
    }

    @Override
    public ValueFormatter<ARGBColor> argbColor(Component transparentFallback) {
        return new ARGBColorFormatter(transparentFallback);
    }

    @Override
    public ValueFormatter<ItemStack> itemStack() {
        return value -> PlatformTypes.internal(value).displayName();
    }

    @Override
    public ValueFormatter<BlockData> blockData() {
        return blockData;
    }

    @Override
    public ValueFormatter<Profile> profile() {
        return value -> Component.object(PlatformTypes.internal(value));
    }

    @Override
    public ValueFormatter<Pose> pose() {
        return value -> Component.translatable("easyarmorstands.property.mannequin.pose."
                + PlatformTypes.internal(value).name().toLowerCase(Locale.ROOT).replace("_", "-"));
    }
}
