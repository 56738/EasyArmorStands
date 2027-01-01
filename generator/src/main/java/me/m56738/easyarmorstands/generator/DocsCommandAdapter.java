package me.m56738.easyarmorstands.generator;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import me.m56738.easyarmorstands.platform.block.PlatformBlockData;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.command.CommandSuggestionProvider;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.ComponentSerializer;
import org.joml.Vector3dc;

import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Creates commands which can be inspected without a server, but not executed.
 */
final class DocsCommandAdapter<S> implements CommandAdapter<S> {
    @Override
    public Predicate<S> anyPermission(String... permissions) {
        return new CommandRequirement<>(Arrays.stream(permissions)
                .map(MarkdownTable::code)
                .collect(Collectors.toCollection(LinkedHashSet::new)));
    }

    private RequiredArgumentBuilder<S, ?> argument(String name) {
        return RequiredArgumentBuilder.argument(name, StringArgumentType.word());
    }

    @Override
    public CommandSource mapSource(S source) {
        throw new UnsupportedOperationException();
    }

    @Override
    public S withEntity(S source, PlatformEntity entity) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ComponentSerializer<Component, Component, Message> messageSerializer() {
        throw new UnsupportedOperationException();
    }

    @Override
    public SuggestionProvider<S> suggestions(CommandSuggestionProvider<S> provider) {
        return (_, builder) -> builder.buildFuture();
    }

    @Override
    public RequiredArgumentBuilder<S, ?> booleanArgument(String name) {
        return argument(name);
    }

    @Override
    public boolean getBoolean(CommandContext<S> context, String name) {
        throw new UnsupportedOperationException();
    }

    @Override
    public RequiredArgumentBuilder<S, ?> integerArgument(String name, int min, int max) {
        return argument(name);
    }

    @Override
    public int getInteger(CommandContext<S> context, String name) {
        throw new UnsupportedOperationException();
    }

    @Override
    public RequiredArgumentBuilder<S, ?> floatArgument(String name, float min, float max) {
        return argument(name);
    }

    @Override
    public float getFloat(CommandContext<S> context, String name) {
        throw new UnsupportedOperationException();
    }

    @Override
    public RequiredArgumentBuilder<S, ?> doubleArgument(String name, double min, double max) {
        return argument(name);
    }

    @Override
    public double getDouble(CommandContext<S> context, String name) {
        throw new UnsupportedOperationException();
    }

    @Override
    public RequiredArgumentBuilder<S, ?> wordArgument(String name) {
        return argument(name);
    }

    @Override
    public RequiredArgumentBuilder<S, ?> greedyStringArgument(String name) {
        return argument(name);
    }

    @Override
    public String getString(CommandContext<S> context, String name) {
        throw new UnsupportedOperationException();
    }

    @Override
    public RequiredArgumentBuilder<S, ?> entityArgument(String name) {
        return argument(name);
    }

    @Override
    public PlatformEntity getEntity(CommandContext<S> context, String name) {
        throw new UnsupportedOperationException();
    }

    @Override
    public RequiredArgumentBuilder<S, ?> entitiesArgument(String name) {
        return argument(name);
    }

    @Override
    public Collection<PlatformEntity> getEntities(CommandContext<S> context, String name) {
        throw new UnsupportedOperationException();
    }

    @Override
    public RequiredArgumentBuilder<S, ?> playersArgument(String name) {
        return argument(name);
    }

    @Override
    public Collection<PlatformPlayer> getPlayers(CommandContext<S> context, String name) {
        throw new UnsupportedOperationException();
    }

    @Override
    public RequiredArgumentBuilder<S, ?> positionArgument(String name) {
        return argument(name);
    }

    @Override
    public Vector3dc getPosition(CommandContext<S> context, String name) {
        throw new UnsupportedOperationException();
    }

    @Override
    public RequiredArgumentBuilder<S, ?> blockDataArgument(String name) {
        return argument(name);
    }

    @Override
    public PlatformBlockData getBlockData(CommandContext<S> context, String name) {
        throw new UnsupportedOperationException();
    }

    @Override
    public RequiredArgumentBuilder<S, ?> namedColorArgument(String name) {
        return argument(name);
    }

    @Override
    public TextColor getNamedColor(CommandContext<S> context, String name) {
        throw new UnsupportedOperationException();
    }

    @Override
    public RequiredArgumentBuilder<S, ?> hexColorArgument(String name) {
        return argument(name);
    }

    @Override
    public TextColor getHexColor(CommandContext<S> context, String name) {
        throw new UnsupportedOperationException();
    }
}
