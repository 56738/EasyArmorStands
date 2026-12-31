package me.m56738.easyarmorstands.paper.addon;

import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.paper.EasyArmorStandsPaperImpl;
import me.m56738.easyarmorstands.paper.api.EasyArmorStandsPaper;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.Plugin;

record PaperAddonContextImpl(Plugin plugin, EasyArmorStandsPaperImpl impl, String name) implements PaperAddonContext {
    @Override
    public EasyArmorStandsPaper eas() {
        return impl;
    }

    @Override
    public ConfigurationSection config() {
        return impl.getPaperConfiguration().integration(name);
    }

    @Override
    public ItemStack parseItemStack(ConfigurationSection section) {
        return impl.parseItemStack(section);
    }
}
