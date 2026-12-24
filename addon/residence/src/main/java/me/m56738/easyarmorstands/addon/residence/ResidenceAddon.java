package me.m56738.easyarmorstands.addon.residence;

import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.addon.paper.api.RegionAddon;

public class ResidenceAddon extends RegionAddon {
    public ResidenceAddon(PaperAddonContext context) {
        super(context, ResidencePrivilegeChecker::new);
        context.registerPermissions(ResidencePermissions.class);
    }
}
