package me.m56738.easyarmorstands.paper.api.region;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface RegionPrivilegeChecker {
    boolean isAllowed(Player player, Location location);

    default boolean isAllowed(Player player, Location location, boolean silent) {
        return isAllowed(player, location);
    }

    boolean canBypass(Player player);

    void sendCreateError(Player player, PropertyContainer properties);

    void sendDestroyError(Player player, Element element);

    void sendEditError(Player player, Element element);
}
