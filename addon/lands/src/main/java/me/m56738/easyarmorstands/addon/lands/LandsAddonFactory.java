package me.m56738.easyarmorstands.addon.lands;

import me.m56738.easyarmorstands.addon.api.Addon;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonFactory;

public class LandsAddonFactory implements PaperAddonFactory {
    @Override
    public String name() {
        return "Lands";
    }

    @Override
    public boolean isAvailable() {
        return PaperAddonFactory.isPluginEnabled("Lands")
                && PaperAddonFactory.hasClass("me.angeschossen.lands.api.LandsIntegration");
    }

    @Override
    public Addon create(PaperAddonContext context) {
        return new LandsAddon(context);
    }
}
