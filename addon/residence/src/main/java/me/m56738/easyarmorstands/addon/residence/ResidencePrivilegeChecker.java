package me.m56738.easyarmorstands.addon.residence;

import com.bekvon.bukkit.residence.containers.Flags;
import com.bekvon.bukkit.residence.protection.FlagPermissions;
import me.m56738.easyarmorstands.addon.api.MessageFormatter;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.paper.api.region.RegionPrivilegeChecker;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class ResidencePrivilegeChecker implements RegionPrivilegeChecker {
    private static final String BYPASS_PERMISSION = "easyarmorstands.residence.bypass";
    private final MessageFormatter messageFormatter;

    public ResidencePrivilegeChecker(MessageFormatter messageFormatter) {
        this.messageFormatter = messageFormatter;
    }

    @Override
    public boolean isAllowed(Player player, Location location) {
        try {
            FlagPermissions perms = FlagPermissions.getPerms(location, player);
            return perms.playerHas(player, Flags.build, true);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean canBypass(Player player) {
        return player.hasPermission(BYPASS_PERMISSION);
    }

    @Override
    public void sendCreateError(Player player, PropertyContainer properties) {
        player.sendMessage(messageFormatter.error(Component.translatable("easyarmorstands.error.residence.deny-create")));
    }

    @Override
    public void sendDestroyError(Player player, Element element) {
        player.sendMessage(messageFormatter.error(Component.translatable("easyarmorstands.error.residence.deny-destroy")));
    }

    @Override
    public void sendEditError(Player player, Element element) {
        player.sendMessage(messageFormatter.error(Component.translatable("easyarmorstands.error.residence.deny-select")));
    }
}
