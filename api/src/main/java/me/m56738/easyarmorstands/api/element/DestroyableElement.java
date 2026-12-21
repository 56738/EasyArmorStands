package me.m56738.easyarmorstands.api.element;

import me.m56738.easyarmorstands.platform.api.entity.Player;

/**
 * An element which can be destroyed.
 */
public interface DestroyableElement extends Element {
    /**
     * Destroys this element.
     */
    void destroy();

    /**
     * Checks whether a player is allowed to destroy this element.
     *
     * @param player the player
     * @return whether the element may be destroyed
     */
    boolean canDestroy(Player player);
}
