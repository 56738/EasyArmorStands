package me.m56738.easyarmorstands.platform.paper.command;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.paper.entity.PaperPlayer;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.audience.ForwardingAudience;
import org.jspecify.annotations.Nullable;

public record PaperCommandSource(CommandSourceStack source) implements CommandSource, ForwardingAudience.Single {
    @Override
    public Audience audience() {
        return source.getSender();
    }

    @Override
    public @Nullable PlatformPlayer executorPlayer() {
        if (source.getExecutor() instanceof org.bukkit.entity.Player player) {
            return PaperPlayer.fromNative(player);
        }
        return null;
    }
}
