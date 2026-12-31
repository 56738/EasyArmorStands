package me.m56738.easyarmorstands.addon.griefdefender;

import me.m56738.easyarmorstands.addon.api.Addon;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonFactory;

public class GriefDefenderAddonFactory implements PaperAddonFactory {
    @Override
    public String name() {
        return "GriefDefender";
    }

    @Override
    public boolean isAvailable() {
        return PaperAddonFactory.isPluginEnabled("GriefDefender");
    }

    @Override
    public Class<?> permissions() {
        return GriefDefenderPermissions.class;
    }

    @Override
    public Addon create(PaperAddonContext context) {
        return new GriefDefenderAddon(context);
    }
}
