package me.m56738.easyarmorstands.platform.modded.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import me.m56738.easyarmorstands.platform.command.CommandRegistrar;
import me.m56738.easyarmorstands.platform.command.VanillaCommand;
import net.minecraft.commands.CommandSourceStack;
import org.jspecify.annotations.Nullable;

public record ModdedCommandRegistrar(CommandDispatcher<CommandSourceStack> dispatcher) implements CommandRegistrar<CommandSourceStack> {
    @Override
    public void register(LiteralCommandNode<CommandSourceStack> node) {
        dispatcher.getRoot().addChild(node);
    }

    @Override
    public @Nullable VanillaCommand<CommandSourceStack> findVanillaCommand(String name) {
        CommandNode<CommandSourceStack> node = dispatcher.getRoot().getChild(name);
        return node != null ? new VanillaCommand<>(node, node.getRequirement()) : null;
    }
}
