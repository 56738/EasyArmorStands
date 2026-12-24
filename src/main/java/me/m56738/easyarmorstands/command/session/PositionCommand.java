package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.util.EasFormat;
import me.m56738.easyarmorstands.util.Util;
import net.kyori.adventure.text.Component;
import org.joml.Vector3dc;

public class PositionCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SessionCommandHelper<S> helper;

    public PositionCommand(CommandAdapter<S> adapter, SessionCommandHelper<S> helper) {
        this.adapter = adapter;
        this.helper = helper;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("position")
                .requires(adapter.permission(Permissions.POSITION))
                .executes(this::show)
                .then(adapter.positionArgument("value")
                        .executes(this::set));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.position.set");
    }

    private int show(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PropertyContainer properties = helper.element(source).getProperties();
        Property<Location> property = properties.getOrNull(EntityPropertyTypes.LOCATION);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.property-not-supported"));
            return 0;
        }
        Location location = property.getValue();
        Vector3dc position = location.position();
        source.sendMessage(Message.editableValue(
                Message.component("easyarmorstands.command.value.position"),
                property.getDefinition().getFormatter().format(location),
                "/eas position " + position.x() + " " + position.y() + " " + position.z()));
        return Command.SINGLE_SUCCESS;
    }

    private int set(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        Vector3dc position = adapter.getPosition(context, "value");
        PropertyContainer properties = helper.element(source).getProperties();
        Property<Location> property = properties.getOrNull(EntityPropertyTypes.LOCATION);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.property-not-supported"));
            return 0;
        }
        Location location = property.getValue().withPosition(position);
        Component description = Component.translatable("easyarmorstands.history.move", EasFormat.formatPosition(position));
        helper.performChange(source, description, writer -> writer.set(property, location));
        source.sendMessage(Message.success("easyarmorstands.success.moved", Util.formatLocation(location)));
        return Command.SINGLE_SUCCESS;
    }
}
