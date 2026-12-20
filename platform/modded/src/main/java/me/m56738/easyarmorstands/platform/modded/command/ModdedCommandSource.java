package me.m56738.easyarmorstands.platform.modded.command;

import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.modded.ModdedPlatform;
import me.m56738.easyarmorstands.platform.modded.entity.ModdedPlayer;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.audience.ForwardingAudience;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

public record ModdedCommandSource(ModdedPlatform platform, CommandSourceStack source) implements CommandSource, ForwardingAudience.Single {
    @Override
    public Audience audience() {
        return platform.getAdventure().audience(source);
    }

    @Override
    public @Nullable PlatformPlayer executorPlayer() {
        if (source.getEntity() instanceof ServerPlayer player) {
            return ModdedPlayer.fromNative(platform, player);
        }
        return null;
    }

    @Override
    public boolean hasPermission(String permission) {
        return platform.hasPermission(source, permission);
    }
}
