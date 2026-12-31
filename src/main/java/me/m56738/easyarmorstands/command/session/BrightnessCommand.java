package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.PropertyPermissions;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.entity.Display.Brightness;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.block.PlatformBlock;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;

import java.util.Optional;

import static me.m56738.easyarmorstands.command.DescribedCommand.described;

public class BrightnessCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SessionCommandHelper<S> helper;

    public BrightnessCommand(CommandAdapter<S> adapter, SessionCommandHelper<S> helper) {
        this.adapter = adapter;
        this.helper = helper;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("brightness")
                .requires(adapter.permission(PropertyPermissions.DISPLAY_BRIGHTNESS))
                .then(adapter.literal("block")
                        .then(adapter.integerArgument("value", 0, 15)
                                .executes(described("easyarmorstands.command.description.brightness.block", this::setBlockLight))))
                .then(adapter.literal("sky")
                        .then(adapter.integerArgument("value", 0, 15)
                                .executes(described("easyarmorstands.command.description.brightness.sky", this::setSkyLight))))
                .then(adapter.literal("here")
                        .executes(described("easyarmorstands.command.description.brightness.here", this::setHere)))
                .then(adapter.literal("reset")
                        .executes(described("easyarmorstands.command.description.brightness.reset", this::reset)));
    }

    private int setBlockLight(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        int blockLight = adapter.getInteger(context, "value");
        PropertyContainer properties = helper.properties(source);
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
        return helper.performChange(source, property, brightness);
    }

    private int setSkyLight(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        int skyLight = adapter.getInteger(context, "value");
        PropertyContainer properties = helper.properties(source);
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
        return helper.performChange(source, property, brightness);
    }

    private int setHere(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PlatformPlayer player = adapter.requireExecutorPlayer(source);
        PropertyContainer properties = helper.properties(source);
        Property<Optional<Brightness>> property = properties.getOrNull(DisplayPropertyTypes.BRIGHTNESS);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.brightness-unsupported"));
            return 0;
        }
        PlatformBlock block = player.world().getBlock(player.location());
        Optional<Brightness> brightness = Optional.of(new Brightness(block.blockLight(), block.skyLight()));
        return helper.performChange(source, property, brightness);
    }

    private int reset(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PropertyContainer properties = helper.properties(source);
        Property<Optional<Brightness>> property = properties.getOrNull(DisplayPropertyTypes.BRIGHTNESS);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.brightness-unsupported"));
            return 0;
        }
        Optional<Brightness> brightness = Optional.empty();
        return helper.performChange(source, property, brightness);
    }
}
