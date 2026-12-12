package me.m56738.easyarmorstands.platform.command;

import com.mojang.brigadier.tree.LiteralCommandNode;

public interface CommandRegistrar<S> {
    void register(LiteralCommandNode<S> sender);
}
