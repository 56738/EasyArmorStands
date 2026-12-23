package me.m56738.easyarmorstands.config.serializer;

import me.m56738.easyarmorstands.lib.configurate.serialize.ScalarSerializer;
import me.m56738.easyarmorstands.lib.configurate.serialize.SerializationException;
import me.m56738.easyarmorstands.platform.Platform;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.inventory.ItemType;
import net.kyori.adventure.key.Key;
import org.intellij.lang.annotations.Subst;

import java.lang.reflect.Type;
import java.util.function.Predicate;

public class ItemTypeSerializer extends ScalarSerializer<ItemType> {
    private final Platform platform;

    public ItemTypeSerializer(Platform platform) {
        super(ItemType.class);
        this.platform = platform;
    }

    @Override
    public ItemType deserialize(Type type, Object value) throws SerializationException {
        try {
            @Subst("stone") String key = value.toString();
            return platform.getItemType(Key.key(key));
        } catch (Exception e) {
            throw new SerializationException(e);
        }
    }

    @Override
    protected Object serialize(ItemType item, Predicate<Class<?>> typeSupported) {
        return PlatformTypes.internal(item).key().asMinimalString();
    }
}
