package me.m56738.easyarmorstands.addon.plotsquared.v6;

import me.m56738.easyarmorstands.addon.api.Addon;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonFactory;

public class PlotSquaredAddonFactory implements PaperAddonFactory {
    @Override
    public String name() {
        return "PlotSquared";
    }

    @Override
    public boolean isAvailable() {
        return PaperAddonFactory.isPluginEnabled("PlotSquared");
    }

    @Override
    public Class<?> permissions() {
        return PlotSquaredPermissions.class;
    }

    @Override
    public Addon create(PaperAddonContext context) {
        return new PlotSquaredAddon(context);
    }
}
