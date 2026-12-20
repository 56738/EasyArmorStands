package me.m56738.easyarmorstands.addon.traincarts;

import me.m56738.easyarmorstands.paper.api.EasyArmorStandsPaper;
import me.m56738.easyarmorstands.paper.api.event.menu.ElementMenuOpenEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;

public class TrainCartsAddonListener implements Listener {
    private static final String MODEL_PERMISSION = "easyarmorstands.traincarts.model";

    private final Plugin plugin;
    private final EasyArmorStandsPaper eas;

    public TrainCartsAddonListener(Plugin plugin, EasyArmorStandsPaper eas) {
        this.plugin = plugin;
        this.eas = eas;
    }

    @EventHandler
    public void onOpen(ElementMenuOpenEvent event) {
        if (event.getPlayer().hasPermission(MODEL_PERMISSION)) {
            event.getBuilder().addButton(new TrainCartsModelListingButton(plugin, eas, event.getElement()));
        }
    }
}
