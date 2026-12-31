package me.m56738.easyarmorstands.addon.residence;

import me.m56738.easyarmorstands.addon.api.Addon;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonFactory;

public class ResidenceAddonFactory implements PaperAddonFactory {
    @Override
    public String name() {
        return "Residence";
    }

    @Override
    public boolean isAvailable() {
        return PaperAddonFactory.isPluginEnabled("Residence");
    }

    @Override
    public Class<?> permissions() {
        return ResidencePermissions.class;
    }

    @Override
    public Addon create(PaperAddonContext context) {
        return new ResidenceAddon(context);
    }
}
