package me.m56738.easyarmorstands.platform.modded.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.LiteralCommandNode;
import me.m56738.easyarmorstands.platform.command.CommandRegistrar;
import net.minecraft.commands.CommandSourceStack;

public record ModdedCommandRegistrar(CommandDispatcher<CommandSourceStack> dispatcher) implements CommandRegistrar<CommandSourceStack> {
    @Override
    public void register(LiteralCommandNode<CommandSourceStack> node) {
        dispatcher.getRoot().addChild(node);
    }
}
