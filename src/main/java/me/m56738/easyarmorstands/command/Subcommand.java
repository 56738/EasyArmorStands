package me.m56738.easyarmorstands.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.kyori.adventure.text.Component;

import java.util.function.Predicate;

/**
 * An executable part of a command with its own description and requirement, which can be read from the command tree.
 *
 * @param requirement An additional requirement which doesn't apply to the children of the node.
 */
public record Subcommand<S>(Component description, Predicate<S> requirement, Command<S> command) implements Command<S> {
    public static <S> Command<S> subcommand(String translationKey, Command<S> command) {
        return new Subcommand<>(Component.translatable(translationKey), _ -> true, command);
    }

    public static <S> Command<S> subcommand(String translationKey, Predicate<S> requirement, Command<S> command) {
        return new Subcommand<>(Component.translatable(translationKey), requirement, command);
    }

    @Override
    public int run(CommandContext<S> context) throws CommandSyntaxException {
        if (!requirement.test(context.getSource())) {
            throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().create();
        }
        return command.run(context);
    }
}
