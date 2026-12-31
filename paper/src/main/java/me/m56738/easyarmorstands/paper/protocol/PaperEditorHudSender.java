package me.m56738.easyarmorstands.paper.protocol;

import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.paper.entity.PaperPlayer;
import me.m56738.easyarmorstands.protocol.EditorHudCodec;
import me.m56738.easyarmorstands.protocol.EditorHudSender;
import me.m56738.easyarmorstands.protocol.EditorHudState;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class PaperEditorHudSender implements EditorHudSender {
    private final Plugin plugin;
    private final String channel = EditorHudSender.CHANNEL.asString();

    public PaperEditorHudSender(Plugin plugin) {
        this.plugin = plugin;
    }

    public void register() {
        plugin.getServer().getMessenger().registerOutgoingPluginChannel(plugin, channel);
    }

    public void unregister() {
        plugin.getServer().getMessenger().unregisterOutgoingPluginChannel(plugin, channel);
    }

    @Override
    public boolean canSend(PlatformPlayer player) {
        Player nativePlayer = PaperPlayer.toNative(player);
        return nativePlayer.isOnline() && nativePlayer.getListeningPluginChannels().contains(channel);
    }

    @Override
    public void send(PlatformPlayer player, EditorHudState state) {
        Player nativePlayer = PaperPlayer.toNative(player);
        if (!nativePlayer.isOnline() || !nativePlayer.getListeningPluginChannels().contains(channel)) {
            return;
        }
        nativePlayer.sendPluginMessage(plugin, channel, EditorHudCodec.encode(state, nativePlayer.locale()));
    }
}
