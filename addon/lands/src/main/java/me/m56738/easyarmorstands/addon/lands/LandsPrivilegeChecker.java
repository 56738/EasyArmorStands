package me.m56738.easyarmorstands.addon.lands;

import me.angeschossen.lands.api.LandsIntegration;
import me.angeschossen.lands.api.flags.type.RoleFlag;
import me.angeschossen.lands.api.land.Area;
import me.m56738.easyarmorstands.paper.api.region.RegionCheckResult;
import me.m56738.easyarmorstands.paper.api.region.RegionPrivilegeChecker;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class LandsPrivilegeChecker implements RegionPrivilegeChecker {
    private static final String BYPASS_PERMISSION = "easyarmorstands.lands.bypass";
    private final LandsIntegration integration;
    private final RoleFlag flag;

    public LandsPrivilegeChecker(LandsIntegration integration, RoleFlag flag) {
        this.integration = integration;
        this.flag = flag;
    }

    @Override
    public RegionCheckResult check(Player player, Location location) {
        return isAllowed(player, location) ? RegionCheckResult.allow() : RegionCheckResult.deny();
    }

    private boolean isAllowed(Player player, Location location) {
        if (!location.getChunk().isLoaded()) {
            return false;
        }
        Area area = integration.getArea(location);
        if (area == null) {
            return true;
        }
        return area.hasRoleFlag(player.getUniqueId(), flag);
    }

    @Override
    public boolean canBypass(Player player) {
        return player.hasPermission(BYPASS_PERMISSION);
    }
}
