package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.PropertyFormatter;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.entity.Display.Brightness;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.block.PlatformBlock;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.reference.Reference;
import net.kyori.adventure.text.Component;

import java.util.Optional;

public class BrightnessCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;
    private final Reference<PropertyFormatter> propertyFormatter;

    public BrightnessCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver, Reference<PropertyFormatter> propertyFormatter) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
        this.propertyFormatter = propertyFormatter;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("brightness")
                .requires(selectionResolver.propertyPermission(DisplayPropertyTypes.BRIGHTNESS))
                .then(adapter.literal("block")
                        .then(adapter.integerArgument("value", 0, 15)
                                .executes(this::setBlockLight)))
                .then(adapter.literal("sky")
                        .then(adapter.integerArgument("value", 0, 15)
                                .executes(this::setSkyLight)))
                .then(adapter.literal("here")
                        .executes(this::setHere))
                .then(adapter.literal("reset")
                        .executes(this::reset));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.brightness.here");
    }

    private int setBlockLight(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        int blockLight = adapter.getInteger(context, "value");
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
        Location location = properties.get(EntityPropertyTypes.LOCATION).getValue();
        Property<Optional<Brightness>> property = properties.getOrNull(DisplayPropertyTypes.BRIGHTNESS);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.brightness-unsupported"));
            return 0;
        }
        int skyLight = property.getValue()
                .map(Brightness::skyLight)
                .orElseGet(() -> PlatformTypes.internal(location.world()).getBlock(location).skyLight());
        Optional<Brightness> brightness = Optional.of(new Brightness(blockLight, skyLight));
        if (!property.setValue(brightness)) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-change"));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-brightness",
                adapter.require(propertyFormatter).format(property.getType(), brightness)));
        return Command.SINGLE_SUCCESS;
    }

    private int setSkyLight(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        int skyLight = adapter.getInteger(context, "value");
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
        Location location = properties.get(EntityPropertyTypes.LOCATION).getValue();
        Property<Optional<Brightness>> property = properties.getOrNull(DisplayPropertyTypes.BRIGHTNESS);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.brightness-unsupported"));
            return 0;
        }
        int blockLight = property.getValue()
                .map(Brightness::blockLight)
                .orElseGet(() -> PlatformTypes.internal(location.world()).getBlock(location).blockLight());
        Optional<Brightness> brightness = Optional.of(new Brightness(blockLight, skyLight));
        if (!property.setValue(brightness)) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-change"));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-brightness",
                adapter.require(propertyFormatter).format(property.getType(), brightness)));
        return Command.SINGLE_SUCCESS;
    }

    private int setHere(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PlatformPlayer player = adapter.requireExecutorPlayer(source);
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
        Property<Optional<Brightness>> property = properties.getOrNull(DisplayPropertyTypes.BRIGHTNESS);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.brightness-unsupported"));
            return 0;
        }
        PlatformBlock block = player.world().getBlock(player.location());
        Optional<Brightness> brightness = Optional.of(new Brightness(block.blockLight(), block.skyLight()));
        if (!property.setValue(brightness)) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-change"));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-brightness",
                adapter.require(propertyFormatter).format(property.getType(), brightness)));
        return Command.SINGLE_SUCCESS;
    }

    private int reset(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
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
                adapter.require(propertyFormatter).format(property.getType(), brightness)));
        return Command.SINGLE_SUCCESS;
    }
}
