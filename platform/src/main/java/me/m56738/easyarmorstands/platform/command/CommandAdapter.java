package me.m56738.easyarmorstands.platform.command;

import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import me.m56738.easyarmorstands.platform.block.PlatformBlockData;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.reference.Reference;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.ComponentSerializer;
import org.joml.Vector3dc;

import java.util.Arrays;
import java.util.Collection;
import java.util.function.Predicate;

public interface CommandAdapter<S> {
    SimpleCommandExceptionType NOT_INITIALIZED = new SimpleCommandExceptionType(new LiteralMessage("Not initialized"));

    CommandSource mapSource(S source);

    default CommandSource getSource(CommandContext<S> context) {
        return mapSource(context.getSource());
    }

    /**
     * Returns a source which executes commands as and at the entity, with the permissions of the original source.
     */
    S withEntity(S source, PlatformEntity entity);

    ComponentSerializer<Component, Component, Message> messageSerializer();

    default LiteralArgumentBuilder<S> literal(String name) {
        return LiteralArgumentBuilder.literal(name);
    }

    SuggestionProvider<S> suggestions(CommandSuggestionProvider<S> provider);

    RequiredArgumentBuilder<S, ?> booleanArgument(String name);

    boolean getBoolean(CommandContext<S> context, String name);

    RequiredArgumentBuilder<S, ?> integerArgument(String name, int min, int max);

    default RequiredArgumentBuilder<S, ?> integerArgument(String name) {
        return integerArgument(name, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    int getInteger(CommandContext<S> context, String name);

    RequiredArgumentBuilder<S, ?> floatArgument(String name, float min, float max);

    default RequiredArgumentBuilder<S, ?> floatArgument(String name, float min) {
        return floatArgument(name, min, Float.MAX_VALUE);
    }

    default RequiredArgumentBuilder<S, ?> floatArgument(String name) {
        return floatArgument(name, -Float.MAX_VALUE);
    }

    float getFloat(CommandContext<S> context, String name);

    RequiredArgumentBuilder<S, ?> doubleArgument(String name, double min, double max);

    default RequiredArgumentBuilder<S, ?> doubleArgument(String name) {
        return doubleArgument(name, -Double.MAX_VALUE, Double.MAX_VALUE);
    }

    double getDouble(CommandContext<S> context, String name);

    RequiredArgumentBuilder<S, ?> wordArgument(String name);

    RequiredArgumentBuilder<S, ?> greedyStringArgument(String name);

    String getString(CommandContext<S> context, String name);

    RequiredArgumentBuilder<S, ?> entityArgument(String name);

    PlatformEntity getEntity(CommandContext<S> context, String name) throws CommandSyntaxException;

    RequiredArgumentBuilder<S, ?> entitiesArgument(String name);

    Collection<PlatformEntity> getEntities(CommandContext<S> context, String name) throws CommandSyntaxException;

    RequiredArgumentBuilder<S, ?> playersArgument(String name);

    Collection<PlatformPlayer> getPlayers(CommandContext<S> context, String name) throws CommandSyntaxException;

    RequiredArgumentBuilder<S, ?> positionArgument(String name);

    Vector3dc getPosition(CommandContext<S> context, String name) throws CommandSyntaxException;

    RequiredArgumentBuilder<S, ?> blockDataArgument(String name);

    PlatformBlockData getBlockData(CommandContext<S> context, String name);

    RequiredArgumentBuilder<S, ?> namedColorArgument(String name);

    TextColor getNamedColor(CommandContext<S> context, String name);

    RequiredArgumentBuilder<S, ?> hexColorArgument(String name);

    TextColor getHexColor(CommandContext<S> context, String name);

    default CommandSyntaxException createException(Component message) {
        return new SimpleCommandExceptionType(messageSerializer().serialize(message)).create();
    }

    default Predicate<S> permission(String permission) {
        return anyPermission(permission);
    }

    /**
     * Requires at least one of the permissions.
     */
    default Predicate<S> anyPermission(String... permissions) {
        return s -> {
            CommandSource source = mapSource(s);
            return Arrays.stream(permissions).anyMatch(source::hasPermission);
        };
    }

    /**
     * Requires at least one of the permissions, but lets click events run the command without asking the player for
     * confirmation. Only suitable for commands which are harmless if a player is tricked into running them.
     */
    default Predicate<S> anyPermissionUnrestricted(String... permissions) {
        return anyPermission(permissions);
    }

    default <T> T require(Reference<T> reference) throws CommandSyntaxException {
        if (!reference.isValid()) {
            throw NOT_INITIALIZED.create();
        }
        return reference.get();
    }

    default PlatformPlayer requireExecutorPlayer(CommandSource source) throws CommandSyntaxException {
        PlatformPlayer player = source.executorPlayer();
        if (player == null) {
            throw createException(Component.translatable("permissions.requires.player"));
        }
        return player;
    }
}
