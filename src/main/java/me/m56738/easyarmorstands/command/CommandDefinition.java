package me.m56738.easyarmorstands.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.kyori.adventure.text.Component;

public interface CommandDefinition<S> {
    LiteralArgumentBuilder<S> create();

    Component description();
}
