package me.m56738.easyarmorstands.paper.api.region;

import org.bukkit.plugin.Plugin;

public interface RegionPrivilegeManager {
    void registerPrivilegeChecker(Plugin plugin, RegionPrivilegeChecker privilegeChecker);

    void unregisterPrivilegeChecker(RegionPrivilegeChecker privilegeChecker);
}
