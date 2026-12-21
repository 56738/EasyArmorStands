package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.element.ElementSpawnRequest;
import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.element.ElementTypeRegistry;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.TreeMap;

public class ElementTypeRegistryImpl implements ElementTypeRegistry {
    private final EasyArmorStandsCommon eas;
    private final Map<Key, ElementType> types = new TreeMap<>();

    public ElementTypeRegistryImpl(EasyArmorStandsCommon eas) {
        this.eas = eas;
    }

    @Override
    public void register(ElementType type) {
        if (types.putIfAbsent(type.key(), type) != null) {
            throw new IllegalArgumentException("Element type already registered: " + type.key().asString());
        }
    }

    @Override
    public void unregister(ElementType type) {
        types.remove(type.key(), type);
    }

    @Override
    public @Nullable ElementType getOrNull(Key key) {
        return types.get(key);
    }

    @Override
    public ElementSpawnRequest spawnRequest(ElementType type) {
        return new ElementSpawnRequestImpl(eas, type);
    }
}
