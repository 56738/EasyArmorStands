package me.m56738.easyarmorstands.protocol;

import me.m56738.easyarmorstands.api.EasyArmorStands;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import net.kyori.adventure.key.Key;

public interface EditorHudSender {
    Key CHANNEL = EasyArmorStands.key("hud/v1");

    boolean canSend(PlatformPlayer player);

    void send(PlatformPlayer player, EditorHudState state);
}
