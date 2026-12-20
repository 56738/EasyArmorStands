package me.m56738.easyarmorstands.config.serializer;

import me.m56738.easyarmorstands.lib.configurate.ConfigurationNode;
import me.m56738.easyarmorstands.lib.configurate.serialize.SerializationException;
import me.m56738.easyarmorstands.lib.configurate.serialize.TypeSerializer;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.util.ItemTemplate;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.Locale;

/**
 * Reads an item in the {@link ItemTemplate} format, rendered without a player locale.
 */
@NullMarked
public class ItemStackSerializer implements TypeSerializer<ItemStack> {
    @Override
    public ItemStack deserialize(Type type, ConfigurationNode node) throws SerializationException {
        ItemTemplate template = node.get(ItemTemplate.class);
        if (template == null) {
            throw new SerializationException(node, type, "Missing item");
        }
        return template.render(Locale.US);
    }

    @Override
    public void serialize(Type type, @Nullable ItemStack obj, ConfigurationNode node) throws SerializationException {
        throw new SerializationException(new UnsupportedOperationException());
    }
}
