package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.editor.display.layer.DisplayBoxLayer;
import me.m56738.easyarmorstands.element.DisplayElement;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.PropertyPermissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import net.kyori.adventure.text.Component;

import static me.m56738.easyarmorstands.command.Subcommand.subcommand;

public class BoxCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SessionCommandHelper<S> helper;

    public BoxCommand(CommandAdapter<S> adapter, SessionCommandHelper<S> helper) {
        this.adapter = adapter;
        this.helper = helper;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("box")
                .requires(adapter.anyPermission(PropertyPermissions.DISPLAY_TRANSLATION, PropertyPermissions.DISPLAY_SIZE))
                .executes(this::edit)
                .then(adapter.literal("width")
                        .requires(adapter.permission(PropertyPermissions.DISPLAY_SIZE))
                        .then(adapter.floatArgument("width")
                                .executes(subcommand("easyarmorstands.command.description.box.width", this::setWidth))))
                .then(adapter.literal("height")
                        .requires(adapter.permission(PropertyPermissions.DISPLAY_SIZE))
                        .then(adapter.floatArgument("height")
                                .executes(subcommand("easyarmorstands.command.description.box.height", this::setHeight))))
                .then(adapter.literal("remove")
                        .requires(adapter.permission(PropertyPermissions.DISPLAY_SIZE))
                        .executes(subcommand("easyarmorstands.command.description.box.remove", this::remove)));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.box");
    }

    private int edit(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        Session session = helper.session(source);
        Element element = helper.element(source);
        if (!(element instanceof DisplayElement<?> displayElement)) {
            source.sendMessage(Message.error("easyarmorstands.error.box-unsupported"));
            return 0;
        }
        session.pushLayer(new DisplayBoxLayer(helper.transactionFactory(), session, displayElement));
        return Command.SINGLE_SUCCESS;
    }

    private int setWidth(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        float value = adapter.getFloat(context, "width");
        PropertyContainer properties = helper.properties(source);
        Property<Float> widthProperty = properties.getOrNull(DisplayPropertyTypes.BOX_WIDTH);
        Property<Float> heightProperty = properties.getOrNull(DisplayPropertyTypes.BOX_HEIGHT);
        if (widthProperty == null || heightProperty == null) {
            source.sendMessage(Message.error("easyarmorstands.error.box-unsupported"));
            return 0;
        }
        return helper.performChange(source, writer -> {
            writer.set(widthProperty, value);
            if (heightProperty.getValue() == 0f) {
                writer.set(heightProperty, value);
            }
        });
    }

    private int setHeight(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        float value = adapter.getFloat(context, "height");
        PropertyContainer properties = helper.properties(source);
        Property<Float> heightProperty = properties.getOrNull(DisplayPropertyTypes.BOX_HEIGHT);
        Property<Float> widthProperty = properties.getOrNull(DisplayPropertyTypes.BOX_WIDTH);
        if (widthProperty == null || heightProperty == null) {
            source.sendMessage(Message.error("easyarmorstands.error.box-unsupported"));
            return 0;
        }
        return helper.performChange(source, writer -> {
            writer.set(heightProperty, value);
            if (widthProperty.getValue() == 0f) {
                writer.set(widthProperty, value);
            }
        });
    }

    private int remove(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PropertyContainer properties = helper.properties(source);
        Property<Float> widthProperty = properties.getOrNull(DisplayPropertyTypes.BOX_WIDTH);
        Property<Float> heightProperty = properties.getOrNull(DisplayPropertyTypes.BOX_HEIGHT);
        if (widthProperty == null || heightProperty == null) {
            source.sendMessage(Message.error("easyarmorstands.error.box-unsupported"));
            return 0;
        }
        return helper.performChange(source, writer -> {
            writer.set(widthProperty, 0f);
            writer.set(heightProperty, 0f);
        });
    }
}
