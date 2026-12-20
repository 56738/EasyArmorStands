package me.m56738.easyarmorstands.addon.bentobox;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.paper.api.region.RegionPrivilegeChecker;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import world.bentobox.bentobox.api.flags.FlagListener;
import world.bentobox.bentobox.lists.Flags;

public class BentoBoxPrivilegeChecker extends FlagListener implements RegionPrivilegeChecker {
    private static final String BYPASS_PERMISSION = "easyarmorstands.bentobox.bypass";

    @Override
    public boolean isAllowed(Player player, Location location) {
        return isAllowed(player, location, true);
    }

    @Override
    public boolean isAllowed(Player player, Location location, boolean silent) {
        BentoBoxActionEvent event = new BentoBoxActionEvent();
        return checkIsland(event, player, location, Flags.ARMOR_STAND, silent);
    }

    @Override
    public boolean canBypass(Player player) {
        return player.hasPermission(BYPASS_PERMISSION);
    }

    @Override
    public void sendCreateError(Player player, PropertyContainer properties) {
    }

    @Override
    public void sendDestroyError(Player player, Element element) {
    }

    @Override
    public void sendEditError(Player player, Element element) {
    }
}
