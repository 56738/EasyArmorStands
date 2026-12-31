package me.m56738.easyarmorstands.addon.paper.api;

import me.m56738.easyarmorstands.addon.api.AddonContext;
import me.m56738.easyarmorstands.paper.api.EasyArmorStandsPaper;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.Nullable;

public interface PaperAddonContext extends AddonContext {
    Plugin plugin();

    EasyArmorStandsPaper eas();

    ConfigurationSection config();

    @Nullable ItemStack parseItemStack(ConfigurationSection section);
}
