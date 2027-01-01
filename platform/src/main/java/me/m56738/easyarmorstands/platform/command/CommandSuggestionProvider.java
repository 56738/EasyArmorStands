package me.m56738.easyarmorstands.platform.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import java.util.concurrent.CompletableFuture;

@FunctionalInterface
public interface CommandSuggestionProvider<S> {
    /**
     * @param context The source of the context isn't always of the same type as the source which executes commands.
     */
    CompletableFuture<Suggestions> getSuggestions(S source, CommandContext<?> context, SuggestionsBuilder builder) throws CommandSyntaxException;
}
