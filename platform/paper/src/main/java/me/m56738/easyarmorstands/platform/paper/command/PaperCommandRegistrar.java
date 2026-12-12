package me.m56738.easyarmorstands.platform.paper.command;

import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import me.m56738.easyarmorstands.platform.command.CommandRegistrar;

public record PaperCommandRegistrar(Commands commands) implements CommandRegistrar<CommandSourceStack> {
    @Override
    public void register(LiteralCommandNode<CommandSourceStack> node) {
        commands.register(node);
    }
}
