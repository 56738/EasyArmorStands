package me.m56738.easyarmorstands.addon.residence;

import com.bekvon.bukkit.residence.Residence;
import com.bekvon.bukkit.residence.containers.Flags;
import com.bekvon.bukkit.residence.containers.lm;
import com.bekvon.bukkit.residence.protection.FlagPermissions;
import me.m56738.easyarmorstands.paper.api.region.RegionCheckResult;
import me.m56738.easyarmorstands.paper.api.region.RegionPrivilegeChecker;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class ResidencePrivilegeChecker implements RegionPrivilegeChecker {
    private static final String BYPASS_PERMISSION = "easyarmorstands.residence.bypass";
    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.builder()
            .character(LegacyComponentSerializer.SECTION_CHAR)
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    @Override
    public RegionCheckResult check(Player player, Location location) {
        boolean allowed;
        try {
            FlagPermissions perms = FlagPermissions.getPerms(location, player);
            allowed = perms.playerHas(player, Flags.build, true);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
        if (allowed) {
            return RegionCheckResult.allow();
        }
        String message = Residence.getInstance().getLM().getMessage(lm.Flag_Deny, Flags.build);
        if (message == null || message.isBlank()) {
            return RegionCheckResult.deny();
        }
        return RegionCheckResult.deny(SERIALIZER.deserialize(message));
    }

    @Override
    public boolean canBypass(Player player) {
        return player.hasPermission(BYPASS_PERMISSION);
    }
}
