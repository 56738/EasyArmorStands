package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.editor.display.layer.DisplayBoxLayer;
import me.m56738.easyarmorstands.element.DisplayElement;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import net.kyori.adventure.text.Component;

public class BoxCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;

    public BoxCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("box")
                .requires(selectionResolver.propertyPermission(DisplayPropertyTypes.TRANSLATION))
                .executes(this::edit)
                .then(LiteralArgumentBuilder.<S>literal("width")
                        .requires(selectionResolver.propertyPermission(DisplayPropertyTypes.BOX_WIDTH))
                        .then(RequiredArgumentBuilder.<S, Float>argument("width", FloatArgumentType.floatArg())
                                .executes(this::setWidth)))
                .then(LiteralArgumentBuilder.<S>literal("height")
                        .requires(selectionResolver.propertyPermission(DisplayPropertyTypes.BOX_HEIGHT))
                        .then(RequiredArgumentBuilder.<S, Float>argument("height", FloatArgumentType.floatArg())
                                .executes(this::setHeight)))
                .then(LiteralArgumentBuilder.<S>literal("remove")
                        .requires(selectionResolver.propertyPermission(DisplayPropertyTypes.BOX_HEIGHT))
                        .executes(this::remove));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.box");
    }

    private int edit(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        Session session = selectionResolver.session(context);
        Element element = selectionResolver.element(context);
        if (!(element instanceof DisplayElement<?>)) {
            source.sendMessage(Message.error("easyarmorstands.error.box-unsupported"));
            return 0;
        }
        PropertyContainer properties = selectionResolver.properties(context, element);
        session.pushLayer(new DisplayBoxLayer(session, properties));
        return Command.SINGLE_SUCCESS;
    }

    private int setWidth(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        float value = FloatArgumentType.getFloat(context, "width");
        PropertyContainer properties = selectionResolver.properties(context, selectionResolver.selection(context));
        Property<Float> widthProperty = properties.getOrNull(DisplayPropertyTypes.BOX_WIDTH);
        if (widthProperty == null) {
            source.sendMessage(Message.error("easyarmorstands.error.box-unsupported"));
            return 0;
        }
        if (!widthProperty.setValue(value)) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-change"));
            return 0;
        }
        Property<Float> heightProperty = properties.getOrNull(DisplayPropertyTypes.BOX_HEIGHT);
        if (heightProperty != null && heightProperty.getValue() == 0f) {
            heightProperty.setValue(value);
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-box-width",
                widthProperty.getType().getValueComponent(value)));
        return Command.SINGLE_SUCCESS;
    }

    private int setHeight(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        float value = FloatArgumentType.getFloat(context, "height");
        PropertyContainer properties = selectionResolver.properties(context, selectionResolver.selection(context));
        Property<Float> heightProperty = properties.getOrNull(DisplayPropertyTypes.BOX_HEIGHT);
        if (heightProperty == null) {
            source.sendMessage(Message.error("easyarmorstands.error.box-unsupported"));
            return 0;
        }
        if (!heightProperty.setValue(value)) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-change"));
            return 0;
        }
        Property<Float> widthProperty = properties.getOrNull(DisplayPropertyTypes.BOX_WIDTH);
        if (widthProperty != null && widthProperty.getValue() == 0f) {
            widthProperty.setValue(value);
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-box-height",
                heightProperty.getType().getValueComponent(value)));
        return Command.SINGLE_SUCCESS;
    }

    private int remove(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        PropertyContainer properties = selectionResolver.properties(context, selectionResolver.selection(context));

        int success = 0;
        Property<Float> widthProperty = properties.getOrNull(DisplayPropertyTypes.BOX_WIDTH);
        Property<Float> heightProperty = properties.getOrNull(DisplayPropertyTypes.BOX_HEIGHT);
        if (widthProperty == null && heightProperty == null) {
            source.sendMessage(Message.error("easyarmorstands.error.box-unsupported"));
            return 0;
        }

        if (widthProperty != null && widthProperty.setValue(0f)) {
            success++;
        }
        if (heightProperty != null && heightProperty.setValue(0f)) {
            success++;
        }

        if (success == 0) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-change"));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.removed-box"));
        return Command.SINGLE_SUCCESS;
    }
}
