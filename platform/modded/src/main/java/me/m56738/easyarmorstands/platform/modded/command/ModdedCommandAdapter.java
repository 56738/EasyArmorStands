package me.m56738.easyarmorstands.platform.modded.command;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.platform.block.BlockData;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.Entity;
import me.m56738.easyarmorstands.platform.entity.Player;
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
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.HexColorArgument;
import net.minecraft.commands.arguments.TeamColorArgument;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.util.Collection;

public record ModdedCommandAdapter(ModdedPlatform platform,
                                   CommandBuildContext buildContext) implements CommandAdapter<CommandSourceStack> {
    @Override
    public CommandSource mapSource(CommandSourceStack source) {
        return new ModdedCommandSource(platform, source);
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
    public RequiredArgumentBuilder<CommandSourceStack, ?> entityArgument(String name) {
        return RequiredArgumentBuilder.argument(name, EntityArgument.entity());
    }

    @Override
    public Entity getEntity(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return ModdedEntity.fromNative(platform, EntityArgument.getEntity(context, name));
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> entitiesArgument(String name) {
        return RequiredArgumentBuilder.argument(name, EntityArgument.entities());
    }

    @Override
    public Collection<Entity> getEntities(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return EntityArgument.getEntities(context, name)
                .stream()
                .<Entity>map(entity -> ModdedEntity.fromNative(platform, entity))
                .toList();
    }

    @Override
    public RequiredArgumentBuilder<CommandSourceStack, ?> playersArgument(String name) {
        return RequiredArgumentBuilder.argument(name, EntityArgument.players());
    }

    @Override
    public Collection<Player> getPlayers(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return EntityArgument.getPlayers(context, name)
                .stream()
                .<Player>map(player -> ModdedPlayer.fromNative(platform, player))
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
    public BlockData getBlockData(CommandContext<CommandSourceStack> context, String name) {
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
}
