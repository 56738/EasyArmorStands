package me.m56738.easyarmorstands.addon.lands;

import me.angeschossen.lands.api.LandsIntegration;
import me.angeschossen.lands.api.flags.type.RoleFlag;
import me.angeschossen.lands.api.land.Area;
import me.m56738.easyarmorstands.addon.api.MessageFormatter;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.paper.api.region.RegionPrivilegeChecker;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class LandsPrivilegeChecker implements RegionPrivilegeChecker {
    private static final String BYPASS_PERMISSION = "easyarmorstands.lands.bypass";
    private final LandsIntegration integration;
    private final RoleFlag flag;
    private final MessageFormatter messageFormatter;

    public LandsPrivilegeChecker(LandsIntegration integration, RoleFlag flag, MessageFormatter messageFormatter) {
        this.integration = integration;
        this.flag = flag;
        this.messageFormatter = messageFormatter;
    }

    @Override
    public boolean isAllowed(Player player, Location location) {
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

    @Override
    public void sendCreateError(Player player, PropertyContainer properties) {
        player.sendMessage(messageFormatter.error(Component.translatable("easyarmorstands.error.lands.deny-create")));
    }

    @Override
    public void sendDestroyError(Player player, Element element) {
        player.sendMessage(messageFormatter.error(Component.translatable("easyarmorstands.error.lands.deny-destroy")));
    }

    @Override
    public void sendEditError(Player player, Element element) {
        player.sendMessage(messageFormatter.error(Component.translatable("easyarmorstands.error.lands.deny-select")));
    }
}
