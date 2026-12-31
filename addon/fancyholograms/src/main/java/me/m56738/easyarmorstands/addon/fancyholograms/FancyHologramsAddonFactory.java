package me.m56738.easyarmorstands.addon.fancyholograms;

import me.m56738.easyarmorstands.addon.api.Addon;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonFactory;

public class FancyHologramsAddonFactory implements PaperAddonFactory {
    @Override
    public String name() {
        return "FancyHolograms";
    }

    @Override
    public boolean isAvailable() {
        return PaperAddonFactory.isPluginEnabled("FancyHolograms");
    }

    @Override
    public Class<?> permissions() {
        return FancyHologramsPermissions.class;
    }

    @Override
    public Addon create(PaperAddonContext context) {
        return new FancyHologramsAddon(context);
    }
}
