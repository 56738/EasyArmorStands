package me.m56738.easyarmorstands.platform.command;

import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import me.m56738.easyarmorstands.platform.block.BlockData;
import me.m56738.easyarmorstands.platform.entity.Entity;
import me.m56738.easyarmorstands.platform.entity.Player;
import me.m56738.easyarmorstands.platform.reference.Reference;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.ComponentSerializer;
import org.joml.Vector3dc;

import java.util.Collection;
import java.util.function.Predicate;

public interface CommandAdapter<S> {
    SimpleCommandExceptionType NOT_INITIALIZED = new SimpleCommandExceptionType(new LiteralMessage("Not initialized"));

    CommandSource mapSource(S source);

    ComponentSerializer<Component, Component, Message> messageSerializer();

    RequiredArgumentBuilder<S, ?> entityArgument(String name);

    Entity getEntity(CommandContext<S> context, String name) throws CommandSyntaxException;

    RequiredArgumentBuilder<S, ?> entitiesArgument(String name);

    Collection<Entity> getEntities(CommandContext<S> context, String name) throws CommandSyntaxException;

    RequiredArgumentBuilder<S, ?> playersArgument(String name);

    Collection<Player> getPlayers(CommandContext<S> context, String name) throws CommandSyntaxException;

    RequiredArgumentBuilder<S, ?> positionArgument(String name);

    Vector3dc getPosition(CommandContext<S> context, String name) throws CommandSyntaxException;

    RequiredArgumentBuilder<S, ?> blockDataArgument(String name);

    BlockData getBlockData(CommandContext<S> context, String name);

    RequiredArgumentBuilder<S, ?> namedColorArgument(String name);

    TextColor getNamedColor(CommandContext<S> context, String name);

    RequiredArgumentBuilder<S, ?> hexColorArgument(String name);

    TextColor getHexColor(CommandContext<S> context, String name);

    default CommandSyntaxException createException(Component message) {
        return new SimpleCommandExceptionType(messageSerializer().serialize(message)).create();
    }

    default Predicate<S> permission(String permission) {
        return s -> mapSource(s).hasPermission(permission);
    }

    default <T> T require(Reference<T> reference) throws CommandSyntaxException {
        if (!reference.isValid()) {
            throw NOT_INITIALIZED.create();
        }
        return reference.get();
    }

    default Player requireExecutorPlayer(CommandSource source) throws CommandSyntaxException {
        Player player = source.executorPlayer();
        if (player == null) {
            throw createException(Component.translatable("permissions.requires.player"));
        }
        return player;
    }
}
