package me.m56738.easyarmorstands.addon.bentobox;

import me.m56738.easyarmorstands.paper.api.region.RegionCheckResult;
import me.m56738.easyarmorstands.paper.api.region.RegionPrivilegeChecker;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import world.bentobox.bentobox.api.flags.Flag;
import world.bentobox.bentobox.api.flags.FlagListener;
import world.bentobox.bentobox.api.user.User;
import world.bentobox.bentobox.lists.Flags;

public class BentoBoxPrivilegeChecker extends FlagListener implements RegionPrivilegeChecker {
    private static final String BYPASS_PERMISSION = "easyarmorstands.bentobox.bypass";

    @Override
    public RegionCheckResult check(Player player, Location location) {
        BentoBoxActionEvent event = new BentoBoxActionEvent();
        if (checkIsland(event, player, location, Flags.ARMOR_STAND, true)) {
            return RegionCheckResult.allow();
        }
        String messageKey = event.getMessageKey();
        if (messageKey == null) {
            return RegionCheckResult.deny();
        }
        // Same message as FlagListener.noGo would send
        User user = User.getInstance(player);
        String description = user.getTranslation(Flags.ARMOR_STAND.getHintReference());
        Component message = user.getTranslationAsComponent(messageKey, "[description]", description);
        if (PlainTextComponentSerializer.plainText().serialize(message).isBlank()) {
            return RegionCheckResult.deny();
        }
        return RegionCheckResult.deny(message);
    }

    @Override
    public void noGo(Event e, Flag flag, boolean silent, String string) {
        // Called by checkIsland when the action is denied, remember the message instead of sending it
        super.noGo(e, flag, true, string);
        if (e instanceof BentoBoxActionEvent event) {
            event.setMessageKey(string);
        }
    }

    @Override
    public boolean canBypass(Player player) {
        return player.hasPermission(BYPASS_PERMISSION);
    }
}
