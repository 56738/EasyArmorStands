package me.m56738.easyarmorstands.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

public interface CommandDefinition<S> {
    LiteralArgumentBuilder<S> create();

    /**
     * The description of the command, including all subcommands which aren't a {@link DescribedCommand}.
     * Null if all subcommands have their own description.
     */
    default @Nullable Component description() {
        return null;
    }
}
