package me.m56738.easyarmorstands.addon.traincarts;

import me.m56738.easyarmorstands.addon.api.Addon;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.paper.api.EasyArmorStandsPaper;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.Nullable;

public class TrainCartsAddon implements Addon {
    private final Plugin plugin;
    private final EasyArmorStandsPaper eas;

    private @Nullable TrainCartsAddonListener listener;

    public TrainCartsAddon(PaperAddonContext context) {
        this.plugin = context.plugin();
        this.eas = context.eas();
        context.registerPermissions(TrainCartsPermissions.class);
    }

    @Override
    public void enable() {
        listener = new TrainCartsAddonListener(plugin, eas);
        plugin.getServer().getPluginManager().registerEvents(listener, plugin);
    }

    @Override
    public void disable() {
        if (listener != null) {
            HandlerList.unregisterAll(listener);
            listener = null;
        }
    }
}
