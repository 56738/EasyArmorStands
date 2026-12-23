package me.m56738.easyarmorstands.config.serializer;

import me.m56738.easyarmorstands.item.ItemRenderer;
import me.m56738.easyarmorstands.item.SimpleItemTemplate;
import me.m56738.easyarmorstands.lib.configurate.ConfigurationNode;
import me.m56738.easyarmorstands.lib.configurate.serialize.SerializationException;
import me.m56738.easyarmorstands.lib.configurate.serialize.TypeSerializer;
import me.m56738.easyarmorstands.platform.Platform;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.inventory.ItemType;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemStack;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemType;
import me.m56738.easyarmorstands.registry.ItemTypeKeys;
import me.m56738.easyarmorstands.util.ItemTemplate;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.List;
import java.util.function.Supplier;

public class ItemTemplateSerializer implements TypeSerializer<ItemTemplate> {
    private final Platform platform;

    public ItemTemplateSerializer(Platform platform) {
        this.platform = platform;
    }

    @Override
    public ItemTemplate deserialize(Type type, ConfigurationNode node) throws SerializationException {
        PlatformItemType itemType = PlatformTypes.internal(node.node("type").get(ItemType.class, (Supplier<ItemType>) () -> platform.getItemType(ItemTypeKeys.AIR)));
        PlatformItemStack template = itemType.createItemStack(node.node("amount").getInt(1))
                .withHideTooltip(node.node("hide-tooltip").getBoolean())
                .withCustomModelData(node.node("custom-model-data").get(Integer.class))
                .withItemModel(node.node("item-model").get(Key.class));
        String name = node.node("name").getString("");
        List<String> description = node.node("description").getList(String.class, List.of());
        return new SimpleItemTemplate(template, name, description, TagResolver.empty(), ItemRenderer.button());
    }

    @Override
    public void serialize(Type type, @Nullable ItemTemplate obj, ConfigurationNode node) throws SerializationException {
        throw new SerializationException(new UnsupportedOperationException());
    }
}
