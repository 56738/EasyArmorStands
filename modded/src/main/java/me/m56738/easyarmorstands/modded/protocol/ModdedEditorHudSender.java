package me.m56738.easyarmorstands.modded.protocol;

import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.modded.ModdedPlatform;
import me.m56738.easyarmorstands.platform.modded.entity.ModdedPlayer;
import me.m56738.easyarmorstands.protocol.EditorHudSender;
import me.m56738.easyarmorstands.protocol.EditorHudState;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.BiConsumer;
import java.util.function.Predicate;

public final class ModdedEditorHudSender implements EditorHudSender {
    private final ModdedPlatform platform;
    private final Predicate<ServerPlayer> canSend;
    private final BiConsumer<ServerPlayer, EditorHudPayload> sender;

    public ModdedEditorHudSender(
            ModdedPlatform platform,
            Predicate<ServerPlayer> canSend,
            BiConsumer<ServerPlayer, EditorHudPayload> sender) {
        this.platform = platform;
        this.canSend = canSend;
        this.sender = sender;
    }

    @Override
    public boolean canSend(PlatformPlayer player) {
        ServerPlayer serverPlayer = ModdedPlayer.toNative(player);
        return !serverPlayer.hasDisconnected() && canSend.test(serverPlayer);
    }

    @Override
    public void send(PlatformPlayer player, EditorHudState state) {
        ServerPlayer serverPlayer = ModdedPlayer.toNative(player);
        if (serverPlayer.hasDisconnected() || !canSend.test(serverPlayer)) {
            return;
        }
        sender.accept(serverPlayer, EditorHudPayload.fromState(platform, player.locale(), state));
    }
}
