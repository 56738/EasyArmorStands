package me.m56738.easyarmorstands.paper.api.region;

import org.bukkit.plugin.Plugin;

public interface RegionPrivilegeManager {
    void register(Plugin plugin, RegionPrivilegeChecker privilegeChecker);

    void unregister(RegionPrivilegeChecker privilegeChecker);
}
