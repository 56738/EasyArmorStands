package me.m56738.easyarmorstands.addon.paper.api;

import me.m56738.easyarmorstands.addon.api.AddonContext;
import me.m56738.easyarmorstands.paper.api.EasyArmorStandsPaper;
import org.bukkit.plugin.Plugin;

public interface PaperAddonContext extends AddonContext {
    Plugin plugin();

    EasyArmorStandsPaper eas();
}
