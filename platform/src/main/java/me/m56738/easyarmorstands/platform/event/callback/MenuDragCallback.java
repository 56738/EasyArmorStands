package me.m56738.easyarmorstands.platform.event.callback;

import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.inventory.PlatformInventory;

public interface MenuDragCallback {
    boolean onDrag(PlatformPlayer player, PlatformInventory inventory);
}
