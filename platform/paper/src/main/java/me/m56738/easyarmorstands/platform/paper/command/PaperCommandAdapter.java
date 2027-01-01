package me.m56738.easyarmorstands.platform.paper.command;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.FinePositionResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.EntitySelectorArgumentResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import io.papermc.paper.math.FinePosition;
import me.m56738.easyarmorstands.platform.block.PlatformBlockData;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.command.CommandSuggestionProvider;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.paper.block.PaperBlockData;
import me.m56738.easyarmorstands.platform.paper.entity.PaperEntity;
import me.m56738.easyarmorstands.platform.paper.entity.PaperPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.ComponentSerializer;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.util.Collection;
import java.util.function.Predicate;

public record PaperCommandAdapter() implements CommandAdapter<CommandSourceStack> {
    @Override
    public CommandSource mapSource(CommandSourceStack source) {
        return new PaperCommandSource(source);
    }

    @Override
    public CommandSourceStack withEntity(CommandSourceStack source, PlatformEntity entity) {
        Entity nativeEntity = PaperEntity.toNative(entity);
        return source.withExecutor(nativeEntity).withLocation(nativeEntity.getLocation());
    }

    @Override
    public ComponentSerializer<Component, Component, Message> messageSerializer() {
        return MessageComponentSerializer.message();
    }

    @Override
    public SuggestionProvider<CommandSourceStack> suggestions(CommandSuggestionProvider<CommandSourceStack> provider) {
        return (context, builder) -> provider.getSuggestions(context.getSource(), context, builder);
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> booleanArgument(String name) {
        return RequiredArgumentBuilder.argument(name, BoolArgumentType.bool());
    }

    @Override
    public boolean getBoolean(CommandContext<CommandSourceStack> context, String name) {
        return BoolArgumentType.getBool(context, name);
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> integerArgument(String name, int min, int max) {
        return RequiredArgumentBuilder.argument(name, IntegerArgumentType.integer(min, max));
    }

    @Override
    public int getInteger(CommandContext<CommandSourceStack> context, String name) {
        return IntegerArgumentType.getInteger(context, name);
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> floatArgument(String name, float min, float max) {
        return RequiredArgumentBuilder.argument(name, FloatArgumentType.floatArg(min, max));
    }

    @Override
    public float getFloat(CommandContext<CommandSourceStack> context, String name) {
        return FloatArgumentType.getFloat(context, name);
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> doubleArgument(String name, double min, double max) {
        return RequiredArgumentBuilder.argument(name, DoubleArgumentType.doubleArg(min, max));
    }

    @Override
    public double getDouble(CommandContext<CommandSourceStack> context, String name) {
        return DoubleArgumentType.getDouble(context, name);
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> wordArgument(String name) {
        return RequiredArgumentBuilder.argument(name, StringArgumentType.word());
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> greedyStringArgument(String name) {
        return RequiredArgumentBuilder.argument(name, StringArgumentType.greedyString());
    }

    @Override
    public String getString(CommandContext<CommandSourceStack> context, String name) {
        return StringArgumentType.getString(context, name);
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> entityArgument(String name) {
        return RequiredArgumentBuilder.argument(name, ArgumentTypes.entity());
    }

    @Override
    public PlatformEntity getEntity(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return PaperEntity.fromNative(context.getArgument(name, EntitySelectorArgumentResolver.class)
                .resolve(context.getSource())
                .getFirst());
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> entitiesArgument(String name) {
        return RequiredArgumentBuilder.argument(name, ArgumentTypes.entities());
    }

    @Override
    public Collection<PlatformEntity> getEntities(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return context.getArgument(name, EntitySelectorArgumentResolver.class)
                .resolve(context.getSource())
                .stream()
                .<PlatformEntity>map(PaperEntity::fromNative)
                .toList();
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> playersArgument(String name) {
        return RequiredArgumentBuilder.argument(name, ArgumentTypes.players());
    }

    @Override
    public Collection<PlatformPlayer> getPlayers(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return context.getArgument(name, PlayerSelectorArgumentResolver.class)
                .resolve(context.getSource())
                .stream()
                .<PlatformPlayer>map(PaperPlayer::fromNative)
                .toList();
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> positionArgument(String name) {
        return RequiredArgumentBuilder.argument(name, ArgumentTypes.finePosition());
    }

    @Override
    @SuppressWarnings("UnstableApiUsage")
    public Vector3dc getPosition(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        FinePosition position = context.getArgument(name, FinePositionResolver.class).resolve(context.getSource());
        return new Vector3d(position.x(), position.y(), position.z());
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> blockDataArgument(String name) {
        return RequiredArgumentBuilder.argument(name, ArgumentTypes.blockState());
    }

    @Override
    public PlatformBlockData getBlockData(CommandContext<CommandSourceStack> context, String name) {
        return PaperBlockData.fromNative(context.getArgument(name, BlockState.class).getBlockData());
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> namedColorArgument(String name) {
        return RequiredArgumentBuilder.argument(name, ArgumentTypes.namedColor());
    }

    @Override
    public TextColor getNamedColor(CommandContext<CommandSourceStack> context, String name) {
        return context.getArgument(name, NamedTextColor.class);
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> hexColorArgument(String name) {
        return RequiredArgumentBuilder.argument(name, ArgumentTypes.hexColor());
    }

    @Override
    public TextColor getHexColor(CommandContext<CommandSourceStack> context, String name) {
        return context.getArgument(name, TextColor.class);
    }

    @Override
    public Predicate<CommandSourceStack> anyPermissionUnrestricted(String... permissions) {
        // Paper 26.4.1 loses the unrestricted marker and tests the predicate using a sender without a name instead.
        // Only that sender and vanilla's silent command sources have an empty name, and they discard all messages.
        Predicate<CommandSourceStack> requirement = anyPermission(permissions);
        return Commands.unrestricted(source -> source.getSender().getName().isEmpty() || requirement.test(source));
    }
}
