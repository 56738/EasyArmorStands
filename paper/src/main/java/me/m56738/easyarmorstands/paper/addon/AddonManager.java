package me.m56738.easyarmorstands.paper.addon;

import me.m56738.easyarmorstands.addon.api.Addon;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonFactory;
import me.m56738.easyarmorstands.paper.EasyArmorStandsPaperImpl;
import me.m56738.easyarmorstands.paper.permission.PaperPermissionRegistrar;
import me.m56738.easyarmorstands.permission.Permissions;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;

public class AddonManager {
    private final List<LoadedAddon> addons = new ArrayList<>();
    private final Plugin plugin;
    private final EasyArmorStandsPaperImpl eas;
    private final PaperPermissionRegistrar permissionRegistrar;
    private final ComponentLogger logger;

    public AddonManager(Plugin plugin, EasyArmorStandsPaperImpl eas, PaperPermissionRegistrar permissionRegistrar, ComponentLogger logger) {
        this.plugin = plugin;
        this.eas = eas;
        this.permissionRegistrar = permissionRegistrar;
        this.logger = logger;
    }

    public void load(ClassLoader loader) {
        for (PaperAddonFactory factory : ServiceLoader.load(PaperAddonFactory.class, loader)) {
            load(factory);
        }
    }

    private void load(PaperAddonFactory factory) {
        String name = factory.name();
        PaperAddonContextImpl context = new PaperAddonContextImpl(plugin, eas, name);
        try {
            if (!context.config().getBoolean("enabled")) {
                return;
            }
        } catch (Throwable e) {
            logger.error("Failed to check if addon is enabled: {}", name, e);
            return;
        }
        try {
            if (!factory.isAvailable()) {
                return;
            }
        } catch (Throwable e) {
            logger.error("Failed to check if addon is available: {}", name, e);
            return;
        }
        Addon addon;
        try {
            addon = factory.create(context);
        } catch (Throwable e) {
            logger.error("Failed to initialize addon: {}", name, e);
            return;
        }
        Class<?> permissions = factory.permissions();
        if (permissions != null) {
            Permissions.registerFields(permissions, permissionRegistrar);
        }
        addons.add(new LoadedAddon(name, addon));
    }

    public void enable() {
        for (LoadedAddon addon : addons) {
            logger.info("Enabling {} integration", addon.name());
            try {
                addon.addon().enable();
            } catch (Throwable e) {
                logger.error("Failed to enable addon: {}", addon.name(), e);
            }
        }
    }

    public void disable() {
        for (int i = addons.size() - 1; i >= 0; i--) {
            LoadedAddon addon = addons.get(i);
            try {
                addon.addon().disable();
            } catch (Throwable e) {
                logger.error("Failed to disable addon: {}", addon.name(), e);
            }
        }
        addons.clear();
    }

    public void reload() {
        for (LoadedAddon addon : addons) {
            try {
                addon.addon().reload();
            } catch (Throwable e) {
                logger.error("Failed to reload addon: {}", addon.name(), e);
            }
        }
    }

    private record LoadedAddon(String name, Addon addon) {
    }
}
