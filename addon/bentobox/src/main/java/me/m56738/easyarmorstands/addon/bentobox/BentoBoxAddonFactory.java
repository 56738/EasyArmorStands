package me.m56738.easyarmorstands.addon.bentobox;

import me.m56738.easyarmorstands.addon.api.Addon;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonFactory;

public class BentoBoxAddonFactory implements PaperAddonFactory {
    @Override
    public String name() {
        return "BentoBox";
    }

    @Override
    public boolean isAvailable() {
        return PaperAddonFactory.isPluginEnabled("BentoBox");
    }

    @Override
    public Class<?> permissions() {
        return BentoBoxPermissions.class;
    }

    @Override
    public Addon create(PaperAddonContext context) {
        return new BentoBoxAddon(context);
    }
}
