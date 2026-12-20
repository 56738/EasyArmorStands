package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.util.Location;
import me.m56738.easyarmorstands.util.Util;
import net.kyori.adventure.text.Component;

public class PitchCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;

    public PitchCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("pitch")
                .requires(selectionResolver.propertyPermission(EntityPropertyTypes.LOCATION))
                .executes(this::show)
                .then(RequiredArgumentBuilder.<S, Float>argument("value", FloatArgumentType.floatArg())
                        .executes(this::set));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.pitch.set");
    }

    private int show(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        PropertyContainer properties = selectionResolver.properties(context, selectionResolver.element(context));
        Property<Location> property = properties.getOrNull(EntityPropertyTypes.LOCATION);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.property-not-supported"));
            return 0;
        }
        float value = property.getValue().pitch();
        source.sendMessage(Message.editableValue(
                Message.component("easyarmorstands.command.value.pitch"),
                Util.formatDegrees(value),
                "/eas pitch " + value));
        return Command.SINGLE_SUCCESS;
    }

    private int set(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        float value = FloatArgumentType.getFloat(context, "value");
        PropertyContainer properties = selectionResolver.properties(context, selectionResolver.element(context));
        Property<Location> property = properties.getOrNull(EntityPropertyTypes.LOCATION);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.property-not-supported"));
            return 0;
        }
        if (!property.setValue(property.getValue().withPitch(value))) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-change"));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-pitch", Util.formatDegrees(value)));
        return Command.SINGLE_SUCCESS;
    }
}
