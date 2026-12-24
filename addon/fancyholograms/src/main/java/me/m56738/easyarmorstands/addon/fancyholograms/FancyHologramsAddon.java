package me.m56738.easyarmorstands.addon.fancyholograms;

import de.oliver.fancyholograms.api.FancyHologramsPlugin;
import de.oliver.fancyholograms.api.HologramManager;
import de.oliver.fancyholograms.api.data.HologramData;
import java.util.List;
import me.m56738.easyarmorstands.addon.api.Addon;
import me.m56738.easyarmorstands.addon.api.MessageFormatter;
import me.m56738.easyarmorstands.addon.fancyholograms.element.HologramElementDiscoverySource;
import me.m56738.easyarmorstands.addon.fancyholograms.element.HologramElementType;
import me.m56738.easyarmorstands.addon.fancyholograms.property.HologramPropertyTypes;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import me.m56738.easyarmorstands.paper.api.EasyArmorStandsPaper;
import net.kyori.adventure.text.Component;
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
        context.registerPermissions(FancyHologramsPermissions.class);
    }

    public MessageFormatter messageFormatter() {
        return messageFormatter;
    }

    @Override
    public void enable() {
        eas.getPropertyTypeRegistry().register(HologramPropertyTypes.DATA, PropertyTypeDefinition.<HologramData>builder()
                .name(Component.text("Data"))
                .formatter(value -> Component.text(value.getClass().getSimpleName()))
                .build());
        eas.getPropertyTypeRegistry().register(HologramPropertyTypes.TEXT, PropertyTypeDefinition.<List<String>>builder()
                .name(Component.translatable("easyarmorstands.property.text-display.text.name"))
                .formatter(value -> Component.text(String.join("\n", value)))
                .canChange(player -> eas.getAdapter().toNative(player).hasPermission(FancyHologramsPermissions.PROPERTY_TEXT))
                .build());

        HologramManager manager = FancyHologramsPlugin.get().getHologramManager();
        HologramElementType type = new HologramElementType(eas, manager, this);
        HologramElementDiscoverySource discoverySource = new HologramElementDiscoverySource(eas.getAdapter(), type, manager);
        listener = new FancyHologramsListener(discoverySource);
        plugin.getServer().getPluginManager().registerEvents(listener, plugin);
    }

    @Override
    public void disable() {
        if (listener != null) {
            HandlerList.unregisterAll(listener);
            listener = null;
        }
        eas.getPropertyTypeRegistry().unregister(HologramPropertyTypes.DATA);
        eas.getPropertyTypeRegistry().unregister(HologramPropertyTypes.TEXT);
    }
}
