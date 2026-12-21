package me.m56738.easyarmorstands.api.menu.click;

import me.m56738.easyarmorstands.platform.api.entity.Player;

public interface MenuClickContext {
    Player getPlayer();

    boolean isLeftClick();

    boolean isRightClick();

    boolean isShiftClick();

    void closeMenu();

    void updateMenu();
}
