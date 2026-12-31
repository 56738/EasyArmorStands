package me.m56738.easyarmorstands.platform.paper.command;

import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import me.m56738.easyarmorstands.platform.command.CommandRegistrar;
import me.m56738.easyarmorstands.platform.command.VanillaCommand;
import org.jspecify.annotations.Nullable;

public record PaperCommandRegistrar(Commands commands) implements CommandRegistrar<CommandSourceStack> {
    @Override
    public void register(LiteralCommandNode<CommandSourceStack> node) {
        commands.register(node);
    }

    @Override
    public @Nullable VanillaCommand<CommandSourceStack> findVanillaCommand(String name) {
        CommandNode<CommandSourceStack> node = commands.getDispatcher().getRoot().getChild(name);
        if (node == null) {
            return null;
        }
        // Paper hides the real requirement of vanilla nodes, node.getRequirement() always fails
        return new VanillaCommand<>(node, Commands.hasPermission("minecraft.command." + name));
    }
}
