package me.m56738.easyarmorstands.addon.griefprevention;

import me.m56738.easyarmorstands.addon.api.MessageFormatter;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.paper.api.region.RegionPrivilegeChecker;
import me.ryanhamshire.GriefPrevention.GriefPrevention;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class GriefPreventionPrivilegeChecker implements RegionPrivilegeChecker {
    private static final String BYPASS_PERMISSION = "easyarmorstands.griefprevention.bypass";
    private final MessageFormatter messageFormatter;

    public GriefPreventionPrivilegeChecker(MessageFormatter messageFormatter) {
        this.messageFormatter = messageFormatter;
    }

    @Override
    public boolean isAllowed(Player player, Location location) {
        String reason = GriefPrevention.instance.allowBuild(player, location, Material.ARMOR_STAND);
        return reason == null;
    }

    @Override
    public boolean canBypass(Player player) {
        return player.hasPermission(BYPASS_PERMISSION);
    }

    @Override
    public void sendCreateError(Player player, PropertyContainer properties) {
        player.sendMessage(messageFormatter.error(Component.translatable("easyarmorstands.error.griefprevention.deny-create")));
    }

    @Override
    public void sendDestroyError(Player player, Element element) {
        player.sendMessage(messageFormatter.error(Component.translatable("easyarmorstands.error.griefprevention.deny-destroy")));
    }

    @Override
    public void sendEditError(Player player, Element element) {
        player.sendMessage(messageFormatter.error(Component.translatable("easyarmorstands.error.griefprevention.deny-select")));
    }
}
