package me.m56738.easyarmorstands.addon.paper.api;

import me.m56738.easyarmorstands.addon.api.Addon;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.jspecify.annotations.Nullable;

public interface PaperAddonFactory {
    String name();

    boolean isAvailable();

    /**
     * The class containing the permission constants of the addon.
     * Used without the integrated plugin to generate the documentation.
     */
    default @Nullable Class<?> permissions() {
        return null;
    }

    Addon create(PaperAddonContext context);

    default void configureDefaults(ConfigurationSection config) {
    }

    static boolean isPluginEnabled(String name) {
        return Bukkit.getPluginManager().getPlugin(name) != null;
    }

    static boolean hasClass(String name) {
        try {
            Class.forName(name);
            return true;
        } catch (Throwable e) {
            return false;
        }
    }
}
