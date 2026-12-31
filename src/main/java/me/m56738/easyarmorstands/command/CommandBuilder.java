package me.m56738.easyarmorstands.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CommandBuilder<S> {
    private final LiteralArgumentBuilder<S> builder;
    private final List<CommandDefinition<S>> definitions = new ArrayList<>();

    public CommandBuilder(LiteralArgumentBuilder<S> builder) {
        this.builder = builder;
    }

    public void register(CommandDefinition<S> factory) {
        definitions.add(factory);
        builder.then(factory.create());
    }

    public List<CommandDefinition<S>> definitions() {
        return Collections.unmodifiableList(definitions);
    }

    public LiteralCommandNode<S> build() {
        return builder.build();
    }
}
