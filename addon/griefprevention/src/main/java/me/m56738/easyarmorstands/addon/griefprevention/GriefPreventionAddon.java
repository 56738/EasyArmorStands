package me.m56738.easyarmorstands.addon.griefprevention;

import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.addon.paper.api.RegionAddon;

public class GriefPreventionAddon extends RegionAddon {
    public GriefPreventionAddon(PaperAddonContext context) {
        super(context, GriefPreventionPrivilegeChecker::new);
        context.registerPermissions(GriefPreventionPermissions.class);
    }
}
