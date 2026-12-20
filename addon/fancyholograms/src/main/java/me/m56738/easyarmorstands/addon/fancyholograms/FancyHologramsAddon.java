package me.m56738.easyarmorstands.addon.fancyholograms;

import de.oliver.fancyholograms.api.FancyHologramsPlugin;
import de.oliver.fancyholograms.api.HologramManager;
import me.m56738.easyarmorstands.addon.api.Addon;
import me.m56738.easyarmorstands.addon.api.MessageFormatter;
import me.m56738.easyarmorstands.addon.fancyholograms.element.HologramElementDiscoverySource;
import me.m56738.easyarmorstands.addon.fancyholograms.element.HologramElementType;
import me.m56738.easyarmorstands.addon.fancyholograms.property.HologramPropertyTypes;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.paper.api.EasyArmorStandsPaper;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.Nullable;

public class FancyHologramsAddon implements Addon {
    private final Plugin plugin;
    private final EasyArmorStandsPaper eas;
    private final MessageFormatter messageFormatter;

    private @Nullable FancyHologramsListener listener;

    public FancyHologramsAddon(PaperAddonContext context) {
        this.plugin = context.plugin();
        this.eas = context.eas();
        this.messageFormatter = context.messageFormatter();
    }

    public MessageFormatter messageFormatter() {
        return messageFormatter;
    }

    @Override
    public void enable() {
        eas.propertyTypeRegistry().register(HologramPropertyTypes.DATA);
        eas.propertyTypeRegistry().register(HologramPropertyTypes.TEXT);

        HologramManager manager = FancyHologramsPlugin.get().getHologramManager();
        HologramElementType type = new HologramElementType(eas, manager, this);
        HologramElementDiscoverySource discoverySource = new HologramElementDiscoverySource(eas.adapter(), type, manager);
        listener = new FancyHologramsListener(discoverySource);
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
