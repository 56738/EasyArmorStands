package me.m56738.easyarmorstands.api.element;

import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.transaction.ChangeWriter;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.Nullable;

public interface ElementTypeRegistry {
    /**
     * @throws IllegalArgumentException If a type with the same key is already registered.
     */
    void register(ElementType type);

    void unregister(ElementType type);

    @Nullable ElementType getOrNull(Key key);

    default ElementType get(Key key) {
        ElementType elementType = getOrNull(key);
        if (elementType == null) {
            throw new UnknownElementTypeException(key);
        }
        return elementType;
    }

    /**
     * Creates the properties of a new element which is placed in front of the player, aligned to the grid of their editor.
     *
     * @see ChangeWriter#spawn(ElementType, PropertyMap)
     */
    PropertyMap createDefaultProperties(ElementType type, Player player);
}
