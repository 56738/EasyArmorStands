package me.m56738.easyarmorstands.addon.huskclaims;

import me.m56738.easyarmorstands.addon.api.Addon;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonFactory;

public class HuskClaimsAddonFactory implements PaperAddonFactory {
    @Override
    public String name() {
        return "HuskClaims";
    }

    @Override
    public boolean isAvailable() {
        return PaperAddonFactory.isPluginEnabled("HuskClaims");
    }

    @Override
    public Class<?> permissions() {
        return HuskClaimsPermissions.class;
    }

    @Override
    public Addon create(PaperAddonContext context) {
        return new HuskClaimsAddon(context);
    }
}
