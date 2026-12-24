package me.m56738.easyarmorstands.addon.bentobox;

import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.addon.paper.api.RegionAddon;

public class BentoBoxAddon extends RegionAddon {
    public BentoBoxAddon(PaperAddonContext context) {
        super(context, BentoBoxPrivilegeChecker::new);
        context.registerPermissions(BentoBoxPermissions.class);
    }
}
