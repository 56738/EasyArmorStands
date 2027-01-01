package me.m56738.easyarmorstands.platform.modded.command;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import me.m56738.easyarmorstands.platform.block.PlatformBlockData;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.command.CommandSuggestionProvider;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.modded.ModdedPlatform;
import me.m56738.easyarmorstands.platform.modded.block.ModdedBlockData;
import me.m56738.easyarmorstands.platform.modded.entity.ModdedEntity;
import me.m56738.easyarmorstands.platform.modded.entity.ModdedPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.ComponentSerializer;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.FloatArgument;
import net.minecraft.commands.arguments.HexColorArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.arguments.TeamColorArgument;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;

public record ModdedCommandAdapter(ModdedPlatform platform,
                                   CommandBuildContext buildContext) implements CommandAdapter<CommandSourceStack> {
    @Override
    public CommandSource mapSource(CommandSourceStack source) {
        return new ModdedCommandSource(platform, source);
    }

    @Override
    public CommandSourceStack withEntity(CommandSourceStack source, PlatformEntity entity) {
        Entity nativeEntity = ModdedEntity.toNative(entity);
        return source.withEntity(nativeEntity)
                .withLevel((ServerLevel) nativeEntity.level())
                .withPosition(nativeEntity.position())
                .withRotation(nativeEntity.getRotationVector());
    }

    @Override
    public ComponentSerializer<Component, Component, Message> messageSerializer() {
        ComponentSerializer<Component, Component, net.minecraft.network.chat.Component> serializer = platform.getAdventure().nonWrappingSerializer();
        return new ComponentSerializer<>() {
            @Override
            public Component deserialize(Message input) {
                if (input instanceof net.minecraft.network.chat.Component component) {
                    return serializer.deserialize(component);
                }
                return Component.text(input.getString());
            }

            @Override
            public Message serialize(Component component) {
                return serializer.serialize(component);
            }
        };
    }

    @Override
    public SuggestionProvider<CommandSourceStack> suggestions(CommandSuggestionProvider<CommandSourceStack> provider) {
        return SuggestionProviders.serverOnly((_, context, builder) -> {
            if (!(context.getSource().entity() instanceof ServerPlayer player)) {
                return builder.buildFuture();
            }
            return provider.getSuggestions(player.createCommandSourceStack(), context, builder);
        });
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> booleanArgument(String name) {
        return RequiredArgumentBuilder.argument(name, BooleanArgument.bool());
    }

    @Override
    public boolean getBoolean(CommandContext<CommandSourceStack> context, String name) {
        return BooleanArgument.getBool(context, name);
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> integerArgument(String name, int min, int max) {
        return RequiredArgumentBuilder.argument(name, IntegerArgument.integer(min, max));
    }

    @Override
    public int getInteger(CommandContext<CommandSourceStack> context, String name) {
        return IntegerArgument.getInteger(context, name);
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> floatArgument(String name, float min, float max) {
        return RequiredArgumentBuilder.argument(name, FloatArgument.floatArg(min, max));
    }

    @Override
    public float getFloat(CommandContext<CommandSourceStack> context, String name) {
        return FloatArgument.getFloat(context, name);
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> doubleArgument(String name, double min, double max) {
        return RequiredArgumentBuilder.argument(name, DoubleArgument.doubleArg(min, max));
    }

    @Override
    public double getDouble(CommandContext<CommandSourceStack> context, String name) {
        return DoubleArgument.getDouble(context, name);
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> wordArgument(String name) {
        return RequiredArgumentBuilder.argument(name, StringArgument.word());
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> greedyStringArgument(String name) {
        return RequiredArgumentBuilder.argument(name, StringArgument.greedyString());
    }

    @Override
    public String getString(CommandContext<CommandSourceStack> context, String name) {
        return StringArgument.getString(context, name);
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> entityArgument(String name) {
        return RequiredArgumentBuilder.argument(name, EntityArgument.entity());
    }

    @Override
    public PlatformEntity getEntity(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return ModdedEntity.fromNative(platform, EntityArgument.getEntity(context, name));
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> entitiesArgument(String name) {
        return RequiredArgumentBuilder.argument(name, EntityArgument.entities());
    }

    @Override
    public Collection<PlatformEntity> getEntities(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return EntityArgument.getEntities(context, name)
                .stream()
                .<PlatformEntity>map(entity -> ModdedEntity.fromNative(platform, entity))
                .toList();
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> playersArgument(String name) {
        return RequiredArgumentBuilder.argument(name, EntityArgument.players());
    }

    @Override
    public Collection<PlatformPlayer> getPlayers(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return EntityArgument.getPlayers(context, name)
                .stream()
                .<PlatformPlayer>map(player -> ModdedPlayer.fromNative(platform, player))
                .toList();
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> positionArgument(String name) {
        return RequiredArgumentBuilder.argument(name, Vec3Argument.vec3(false));
    }

    @Override
    public Vector3dc getPosition(CommandContext<CommandSourceStack> context, String name) {
        Vec3 position = Vec3Argument.getVec3(context, name);
        return new Vector3d(position.x(), position.y(), position.z());
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> blockDataArgument(String name) {
        return RequiredArgumentBuilder.argument(name, BlockStateArgument.block());
    }

    @Override
    public PlatformBlockData getBlockData(CommandContext<CommandSourceStack> context, String name) {
        return ModdedBlockData.fromNative(platform, BlockStateArgument.getBlock(context, name).getState());
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> namedColorArgument(String name) {
        return RequiredArgumentBuilder.argument(name, TeamColorArgument.teamColor());
    }

    @Override
    public TextColor getNamedColor(CommandContext<CommandSourceStack> context, String name) {
        return NamedTextColor.NAMES.valueOrThrow(TeamColorArgument.getTeamColor(context, name).getSerializedName());
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> hexColorArgument(String name) {
        return RequiredArgumentBuilder.argument(name, HexColorArgument.hexColor());
    }

    @Override
    public TextColor getHexColor(CommandContext<CommandSourceStack> context, String name) {
        return TextColor.color(HexColorArgument.getHexColor(context, name));
    }

    @Override
    public Predicate<CommandSourceStack> anyPermission(String... permissions) {
        return platform.createPermissionRequirement(List.of(permissions), true);
    }

    @Override
    public Predicate<CommandSourceStack> anyPermissionUnrestricted(String... permissions) {
        return platform.createPermissionRequirement(List.of(permissions), false);
    }
}
