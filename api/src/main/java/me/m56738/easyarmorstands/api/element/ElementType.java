package me.m56738.easyarmorstands.api.element;

import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.api.transaction.ChangeWriter;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import net.kyori.adventure.key.Keyed;
import net.kyori.adventure.text.Component;

/**
 * The type of the element.
 */
public interface ElementType extends Keyed {
    /**
     * Spawns an element with the properties provided by the context.
     * Only called by transactions, use {@link ChangeWriter#spawn(ElementType, PropertyMap)} instead.
     *
     * @throws ChangeException If the element could not be spawned. Nothing may be left behind.
     */
    Element spawn(ElementSpawnContext context) throws ChangeException;

    /**
     * Modify the default properties of new elements.
     *
     * @see ElementTypeRegistry#createDefaultProperties
     *
     * @param properties the properties which may be modified
     */
    default void applyDefaultProperties(PropertyMap properties) {
    }

    /**
     * Whether the element is spawned at the eye height of the player instead of at their feet.
     *
     * @return true if spawned at eye height
     */
    default boolean isSpawnedAtEyeHeight() {
        return true;
    }

    /**
     * Returns the display name of this element type.
     * <p>
     * For example, this is displayed in spawn buttons and history actions.
     *
     * @return the display name
     */
    Component getDisplayName();

    /**
     * Checks whether a player is allowed to spawn an element of this type.
     *
     * @param player the player
     * @return whether the element may be spawned
     */
    boolean canSpawn(Player player);
}
