package me.m56738.easyarmorstands.addon.worldguard.v7;

import me.m56738.easyarmorstands.addon.api.Addon;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonFactory;

public class WorldGuardAddonFactory implements PaperAddonFactory {
    @Override
    public String name() {
        return "WorldGuard";
    }

    @Override
    public boolean isAvailable() {
        return PaperAddonFactory.isPluginEnabled("WorldGuard")
                && PaperAddonFactory.hasClass("com.sk89q.worldguard.protection.regions.RegionContainer");
    }

    @Override
    public Class<?> permissions() {
        return WorldGuardPermissions.class;
    }

    @Override
    public Addon create(PaperAddonContext context) {
        return new WorldGuardAddon(context);
    }
}
