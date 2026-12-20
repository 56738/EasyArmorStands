package me.m56738.easyarmorstands.addon.headdatabase;

import me.m56738.easyarmorstands.addon.api.Addon;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonFactory;

public class HeadDatabaseAddonFactory implements PaperAddonFactory {
    @Override
    public String name() {
        return "HeadDatabase";
    }

    @Override
    public boolean isAvailable() {
        return PaperAddonFactory.isPluginEnabled("HeadDatabase");
    }

    @Override
    public Addon create(PaperAddonContext context) {
        return new HeadDatabaseAddon(context);
    }
}
