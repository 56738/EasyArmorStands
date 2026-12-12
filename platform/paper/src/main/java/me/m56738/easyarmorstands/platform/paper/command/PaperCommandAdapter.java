package me.m56738.easyarmorstands.platform.paper.command;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;

public record PaperCommandAdapter() implements CommandAdapter<CommandSourceStack> {
    @Override
    public CommandSource mapSource(CommandSourceStack source) {
        return new PaperCommandSource(source);
    }
}
