package me.m56738.easyarmorstands.addon.towny;

import com.palmergames.bukkit.towny.event.executors.TownyActionEventExecutor;
import me.m56738.easyarmorstands.paper.api.region.RegionCheckResult;
import me.m56738.easyarmorstands.paper.api.region.RegionPrivilegeChecker;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class TownyPrivilegeChecker implements RegionPrivilegeChecker {
    private static final String BYPASS_PERMISSION = "easyarmorstands.towny.bypass";

    @Override
    public RegionCheckResult check(Player player, Location location) {
        return isAllowed(player, location) ? RegionCheckResult.allow() : RegionCheckResult.deny();
    }

    private boolean isAllowed(Player player, Location location) {
        return TownyActionEventExecutor.canSwitch(player, location, Material.BLAZE_ROD, true);
    }

    @Override
    public boolean canBypass(Player player) {
        return player.hasPermission(BYPASS_PERMISSION);
    }
}
