package me.m56738.easyarmorstands.addon.worldguard.v7;

import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.addon.paper.api.RegionAddon;

public class WorldGuardAddon extends RegionAddon {
    public WorldGuardAddon(PaperAddonContext context) {
        super(context, WorldGuardPrivilegeChecker::new);
        context.registerPermissions(WorldGuardPermissions.class);
    }
}
