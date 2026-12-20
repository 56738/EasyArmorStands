package me.m56738.easyarmorstands.paper.addon;

import me.m56738.easyarmorstands.addon.api.MessageFormatter;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.lib.configurate.ConfigurationNode;
import me.m56738.easyarmorstands.paper.EasyArmorStandsPaperImpl;
import me.m56738.easyarmorstands.paper.api.EasyArmorStandsPaper;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.NullMarked;

@NullMarked
record PaperAddonContextImpl(Plugin plugin, EasyArmorStandsPaperImpl impl, String name) implements PaperAddonContext {
    @Override
    public EasyArmorStandsPaper eas() {
        return impl;
    }

    @Override
    public MessageFormatter messageFormatter() {
        return MessageFormatterImpl.INSTANCE;
    }

    @Override
    public ConfigurationNode config() {
        return impl.getConfigurationNode().node("integration", name);
    }
}
