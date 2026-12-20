package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.block.Block;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.Display.Brightness;
import me.m56738.easyarmorstands.platform.entity.Player;
import me.m56738.easyarmorstands.platform.util.Location;
import net.kyori.adventure.text.Component;

import java.util.Optional;

public class BrightnessCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;

    public BrightnessCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("brightness")
                .requires(selectionResolver.propertyPermission(DisplayPropertyTypes.BRIGHTNESS))
                .then(LiteralArgumentBuilder.<S>literal("block")
                        .then(RequiredArgumentBuilder.<S, Integer>argument("value", IntegerArgumentType.integer(0, 15))
                                .executes(this::setBlockLight)))
                .then(LiteralArgumentBuilder.<S>literal("sky")
                        .then(RequiredArgumentBuilder.<S, Integer>argument("value", IntegerArgumentType.integer(0, 15))
                                .executes(this::setSkyLight)))
                .then(LiteralArgumentBuilder.<S>literal("here")
                        .executes(this::setHere))
                .then(LiteralArgumentBuilder.<S>literal("reset")
                        .executes(this::reset));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.brightness.here");
    }

    private int setBlockLight(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        int blockLight = IntegerArgumentType.getInteger(context, "value");
        PropertyContainer properties = selectionResolver.properties(context, selectionResolver.selection(context));
        Location location = properties.get(EntityPropertyTypes.LOCATION).getValue();
        Property<Optional<Brightness>> property = properties.getOrNull(DisplayPropertyTypes.BRIGHTNESS);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.brightness-unsupported"));
            return 0;
        }
        int skyLight = property.getValue()
                .map(Brightness::skyLight)
                .orElseGet(() -> location.world().getBlock(location).skyLight());
        Optional<Brightness> brightness = Optional.of(new Brightness(blockLight, skyLight));
        if (!property.setValue(brightness)) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-change"));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-brightness",
                property.getType().getValueComponent(brightness)));
        return Command.SINGLE_SUCCESS;
    }

    private int setSkyLight(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        int skyLight = IntegerArgumentType.getInteger(context, "value");
        PropertyContainer properties = selectionResolver.properties(context, selectionResolver.selection(context));
        Location location = properties.get(EntityPropertyTypes.LOCATION).getValue();
        Property<Optional<Brightness>> property = properties.getOrNull(DisplayPropertyTypes.BRIGHTNESS);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.brightness-unsupported"));
            return 0;
        }
        int blockLight = property.getValue()
                .map(Brightness::blockLight)
                .orElseGet(() -> location.world().getBlock(location).blockLight());
        Optional<Brightness> brightness = Optional.of(new Brightness(blockLight, skyLight));
        if (!property.setValue(brightness)) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-change"));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-brightness",
                property.getType().getValueComponent(brightness)));
        return Command.SINGLE_SUCCESS;
    }

    private int setHere(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        Player player = adapter.requireExecutorPlayer(source);
        PropertyContainer properties = selectionResolver.properties(context, selectionResolver.selection(context));
        Property<Optional<Brightness>> property = properties.getOrNull(DisplayPropertyTypes.BRIGHTNESS);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.brightness-unsupported"));
            return 0;
        }
        Block block = player.world().getBlock(player.location());
        Optional<Brightness> brightness = Optional.of(new Brightness(block.blockLight(), block.skyLight()));
        if (!property.setValue(brightness)) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-change"));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-brightness",
                property.getType().getValueComponent(brightness)));
        return Command.SINGLE_SUCCESS;
    }

    private int reset(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        PropertyContainer properties = selectionResolver.properties(context, selectionResolver.selection(context));
        Property<Optional<Brightness>> property = properties.getOrNull(DisplayPropertyTypes.BRIGHTNESS);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.brightness-unsupported"));
            return 0;
        }
        Optional<Brightness> brightness = Optional.empty();
        if (!property.setValue(brightness)) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-change"));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-brightness",
                property.getType().getValueComponent(brightness)));
        return Command.SINGLE_SUCCESS;
    }
}
