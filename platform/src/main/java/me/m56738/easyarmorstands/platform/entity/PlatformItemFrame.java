package me.m56738.easyarmorstands.platform.entity;

import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemStack;

public interface PlatformItemFrame extends PlatformEntity {
    PlatformItemStack getItem();

    void setItem(ItemStack item);

    boolean isFixed();

    void setFixed(boolean fixed);

    boolean isVisible();

    void setVisible(boolean visible);
}
