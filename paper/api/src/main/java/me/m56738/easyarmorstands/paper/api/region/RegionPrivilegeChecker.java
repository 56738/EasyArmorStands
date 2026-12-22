package me.m56738.easyarmorstands.paper.api.region;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public interface RegionPrivilegeChecker {
    /**
     * Checks whether the player may spawn, edit or destroy elements at the location.
     * <p>
     * Must not send messages to the player, return the message using {@link RegionCheckResult#deny(net.kyori.adventure.text.Component)} instead.
     * The check runs repeatedly, for example while the player moves an element, and the message is only shown when appropriate.
     */
    RegionCheckResult check(Player player, Location location);

    boolean canBypass(Player player);
}
