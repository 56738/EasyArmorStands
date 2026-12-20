package me.m56738.easyarmorstands.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;

public class CommandBuilder<S> {
    private final LiteralArgumentBuilder<S> builder;

    public CommandBuilder(LiteralArgumentBuilder<S> builder) {
        this.builder = builder;
    }

    public void register(CommandDefinition<S> factory) {
        builder.then(factory.create());
    }

    public LiteralCommandNode<S> build() {
        return builder.build();
    }
}
