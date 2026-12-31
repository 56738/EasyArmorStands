package me.m56738.easyarmorstands.platform.command;

import com.mojang.brigadier.tree.LiteralCommandNode;
import org.jspecify.annotations.Nullable;

public interface CommandRegistrar<S> {
    void register(LiteralCommandNode<S> sender);

    @Nullable VanillaCommand<S> findVanillaCommand(String name);
}
