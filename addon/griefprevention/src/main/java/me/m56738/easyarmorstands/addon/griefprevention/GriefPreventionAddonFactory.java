package me.m56738.easyarmorstands.addon.griefprevention;

import me.m56738.easyarmorstands.addon.api.Addon;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonFactory;

public class GriefPreventionAddonFactory implements PaperAddonFactory {
    @Override
    public String name() {
        return "GriefPrevention";
    }

    @Override
    public boolean isAvailable() {
        return PaperAddonFactory.isPluginEnabled("GriefPrevention");
    }

    @Override
    public Class<?> permissions() {
        return GriefPreventionPermissions.class;
    }

    @Override
    public Addon create(PaperAddonContext context) {
        return new GriefPreventionAddon(context);
    }
}
