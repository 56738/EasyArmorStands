package me.m56738.easyarmorstands.addon.plotsquared.v6;

import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.addon.paper.api.RegionAddon;

public class PlotSquaredAddon extends RegionAddon {
    public PlotSquaredAddon(PaperAddonContext context) {
        super(context, () -> new PlotSquaredPrivilegeChecker(context.messageFormatter()));
    }
}
