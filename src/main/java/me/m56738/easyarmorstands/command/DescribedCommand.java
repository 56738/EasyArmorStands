package me.m56738.easyarmorstands.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.kyori.adventure.text.Component;

/**
 * A subcommand with its own description, which can be read from the command tree.
 */
public record DescribedCommand<S>(Component description, Command<S> command) implements Command<S> {
    public static <S> Command<S> described(String translationKey, Command<S> command) {
        return new DescribedCommand<>(Component.translatable(translationKey), command);
    }

    @Override
    public int run(CommandContext<S> context) throws CommandSyntaxException {
        return command.run(context);
    }
}
