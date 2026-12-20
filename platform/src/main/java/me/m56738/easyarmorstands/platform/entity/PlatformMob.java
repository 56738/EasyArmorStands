package me.m56738.easyarmorstands.platform.entity;

import me.m56738.easyarmorstands.platform.entity.PlatformLivingEntity;
public interface PlatformMob extends PlatformLivingEntity {
    boolean hasAI();

    void setAI(boolean ai);
}
