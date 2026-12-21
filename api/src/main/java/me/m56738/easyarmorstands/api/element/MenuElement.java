package me.m56738.easyarmorstands.api.element;

import me.m56738.easyarmorstands.platform.api.entity.Player;

/**
 * An element which is able to show a menu.
 */
public interface MenuElement extends EditableElement {
    /**
     * Opens the menu.
     *
     * @param player the player
     */
    void openMenu(Player player);
}
