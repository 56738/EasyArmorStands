package me.m56738.easyarmorstands.addon.traincarts;

import me.m56738.easyarmorstands.addon.api.Addon;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonFactory;

public class TrainCartsAddonFactory implements PaperAddonFactory {
    @Override
    public String name() {
        return "TrainCarts";
    }

    @Override
    public boolean isAvailable() {
        return PaperAddonFactory.isPluginEnabled("Train_Carts")
                && PaperAddonFactory.hasClass("com.bergerkiller.bukkit.tc.attachments.ui.models.listing.DialogResult");
    }

    @Override
    public Class<?> permissions() {
        return TrainCartsPermissions.class;
    }

    @Override
    public Addon create(PaperAddonContext context) {
        return new TrainCartsAddon(context);
    }
}
