package me.m56738.easyarmorstands.addon.towny;

import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.addon.paper.api.RegionAddon;

public class TownyAddon extends RegionAddon {
    public TownyAddon(PaperAddonContext context) {
        super(context, TownyPrivilegeChecker::new);
        context.registerPermissions(TownyPermissions.class);
    }
}
