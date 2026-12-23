package me.m56738.easyarmorstands.config;

import me.m56738.easyarmorstands.lib.configurate.objectmapping.ConfigSerializable;

@ConfigSerializable
public class LimitConfig {
    public LimitScaleConfig entity = new LimitScaleConfig();
    public LimitScaleConfig displayEntity = new LimitScaleConfig();
}
