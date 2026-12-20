package me.m56738.easyarmorstands.addon.griefdefender;

import com.griefdefender.api.Core;
import com.griefdefender.api.GriefDefender;
import com.griefdefender.api.claim.Claim;
import com.griefdefender.api.claim.TrustTypes;
import me.m56738.easyarmorstands.addon.api.MessageFormatter;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.paper.api.region.RegionPrivilegeChecker;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class GriefDefenderPrivilegeChecker implements RegionPrivilegeChecker {
    private static final String BYPASS_PERMISSION = "easyarmorstands.griefdefender.bypass";
    private final Core core;
    private final MessageFormatter messageFormatter;

    public GriefDefenderPrivilegeChecker(MessageFormatter messageFormatter) {
        this.core = GriefDefender.getCore();
        this.messageFormatter = messageFormatter;
    }

    @Override
    public boolean isAllowed(Player player, Location location) {
        if (!core.isEnabled(location.getWorld().getUID())) {
            return true;
        }
        Claim claim = core.getClaimAt(location);
        if (claim == null || claim.isWilderness()) {
            return true;
        }
        return claim.isUserTrusted(player.getUniqueId(), TrustTypes.BUILDER);
    }

    @Override
    public boolean canBypass(Player player) {
        return player.hasPermission(BYPASS_PERMISSION);
    }

    @Override
    public void sendCreateError(Player player, PropertyContainer properties) {
        player.sendMessage(messageFormatter.error(Component.translatable("easyarmorstands.error.griefdefender.deny-create")));
    }

    @Override
    public void sendDestroyError(Player player, Element element) {
        player.sendMessage(messageFormatter.error(Component.translatable("easyarmorstands.error.griefdefender.deny-destroy")));
    }

    @Override
    public void sendEditError(Player player, Element element) {
        player.sendMessage(messageFormatter.error(Component.translatable("easyarmorstands.error.griefdefender.deny-select")));
    }
}
