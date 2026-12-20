package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.formatter.ValueFormatter;
import me.m56738.easyarmorstands.api.property.type.PropertyFormatter;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.platform.block.PlatformBlockData;
import me.m56738.easyarmorstands.platform.entity.PlatformPose;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemStack;
import me.m56738.easyarmorstands.platform.profile.PlatformProfile;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.jspecify.annotations.NullMarked;

import java.util.Locale;

/**
 * Formats property values, including platform values which the API cannot format.
 */
@NullMarked
public class PropertyFormatterImpl implements PropertyFormatter {
    @Override
    public <T> Component format(PropertyType<T> type, T value) {
        ValueFormatter<T> formatter = type.getFormatter();
        if (formatter != null) {
            return formatter.format(value);
        }
        return switch (value) {
            case PlatformItemStack item -> item.displayName();
            case PlatformBlockData blockData -> Component.text(blockData.getAsString());
            case PlatformProfile profile -> Component.object(profile);
            case PlatformPose pose -> Component.translatable("easyarmorstands.property.mannequin.pose."
                    + pose.name().toLowerCase(Locale.ROOT).replace("_", "-"));
            default -> Component.text(String.valueOf(value));
        };
    }

    @Override
    public <T> String formatAsString(PropertyType<T> type, T value) {
        ValueFormatter<T> formatter = type.getFormatter();
        if (formatter != null) {
            return formatter.formatAsString(value);
        }
        if (value instanceof PlatformBlockData blockData) {
            return blockData.getAsString();
        }
        return PlainTextComponentSerializer.plainText().serialize(format(type, value));
    }
}
