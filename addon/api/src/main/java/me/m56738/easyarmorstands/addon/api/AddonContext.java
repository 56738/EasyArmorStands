package me.m56738.easyarmorstands.addon.api;

import me.m56738.easyarmorstands.lib.configurate.ConfigurationNode;

public interface AddonContext {
    ConfigurationNode config();

    void registerPermissions(Class<?> type);
}
