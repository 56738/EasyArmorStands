package me.m56738.easyarmorstands.addon.griefprevention;

import me.m56738.easyarmorstands.paper.api.region.RegionCheckResult;
import me.m56738.easyarmorstands.paper.api.region.RegionPrivilegeChecker;
import me.ryanhamshire.GriefPrevention.GriefPrevention;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class GriefPreventionPrivilegeChecker implements RegionPrivilegeChecker {
    private static final String BYPASS_PERMISSION = "easyarmorstands.griefprevention.bypass";

    @Override
    public RegionCheckResult check(Player player, Location location) {
        String reason = GriefPrevention.instance.allowBuild(player, location, Material.ARMOR_STAND);
        if (reason == null) {
            return RegionCheckResult.allow();
        }
        if (reason.isBlank()) {
            return RegionCheckResult.deny();
        }
        return RegionCheckResult.deny(LegacyComponentSerializer.legacySection().deserialize(reason));
    }

    @Override
    public boolean canBypass(Player player) {
        return player.hasPermission(BYPASS_PERMISSION);
    }
}
