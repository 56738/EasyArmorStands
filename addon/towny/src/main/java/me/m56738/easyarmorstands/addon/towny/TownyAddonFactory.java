package me.m56738.easyarmorstands.addon.towny;

import me.m56738.easyarmorstands.addon.api.Addon;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonFactory;

public class TownyAddonFactory implements PaperAddonFactory {
    @Override
    public String name() {
        return "Towny";
    }

    @Override
    public boolean isAvailable() {
        return PaperAddonFactory.isPluginEnabled("Towny");
    }

    @Override
    public Class<?> permissions() {
        return TownyPermissions.class;
    }

    @Override
    public Addon create(PaperAddonContext context) {
        return new TownyAddon(context);
    }
}
