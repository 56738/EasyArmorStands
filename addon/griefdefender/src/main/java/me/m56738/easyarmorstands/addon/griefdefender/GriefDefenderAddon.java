package me.m56738.easyarmorstands.addon.griefdefender;

import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.addon.paper.api.RegionAddon;

public class GriefDefenderAddon extends RegionAddon {
    public GriefDefenderAddon(PaperAddonContext context) {
        super(context, GriefDefenderPrivilegeChecker::new);
        context.registerPermissions(GriefDefenderPermissions.class);
    }
}
