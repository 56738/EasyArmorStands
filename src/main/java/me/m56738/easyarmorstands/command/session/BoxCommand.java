package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Arrays;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.editor.display.layer.DisplayBoxLayer;
import me.m56738.easyarmorstands.element.DisplayElement;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.PropertyPermissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.reference.Reference;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import net.kyori.adventure.text.Component;

public class BoxCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;
    private final Reference<PropertyTypeRegistryImpl> propertyTypeRegistry;

    public BoxCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver, Reference<PropertyTypeRegistryImpl> propertyTypeRegistry) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
        this.propertyTypeRegistry = propertyTypeRegistry;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("box")
                .requires(adapter.permission(PropertyPermissions.DISPLAY_TRANSLATION))
                .executes(this::edit)
                .then(adapter.literal("width")
                        .requires(adapter.permission(PropertyPermissions.DISPLAY_SIZE))
                        .then(adapter.floatArgument("width")
                                .executes(this::setWidth)))
                .then(adapter.literal("height")
                        .requires(adapter.permission(PropertyPermissions.DISPLAY_SIZE))
                        .then(adapter.floatArgument("height")
                                .executes(this::setHeight)))
                .then(adapter.literal("remove")
                        .requires(adapter.permission(PropertyPermissions.DISPLAY_SIZE))
                        .executes(this::remove));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.box");
    }

    private int edit(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        Session session = selectionResolver.session(source);
        Element element = selectionResolver.element(source);
        if (!(element instanceof DisplayElement<?>)) {
            source.sendMessage(Message.error("easyarmorstands.error.box-unsupported"));
            return 0;
        }
        PropertyContainer properties = selectionResolver.properties(source, element);
        session.pushLayer(new DisplayBoxLayer(session, properties));
        return Command.SINGLE_SUCCESS;
    }

    private int setWidth(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        float value = adapter.getFloat(context, "width");
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
        Property<Float> widthProperty = properties.getOrNull(DisplayPropertyTypes.BOX_WIDTH);
        if (widthProperty == null) {
            source.sendMessage(Message.error("easyarmorstands.error.box-unsupported"));
            return 0;
        }
        Property<Float> heightProperty = properties.getOrNull(DisplayPropertyTypes.BOX_HEIGHT);
        try {
            widthProperty.setValue(value);
            if (heightProperty != null && heightProperty.getValue() == 0f) {
                heightProperty.setValue(value);
            }
        } catch (ValueChangeException e) {
            source.sendMessage(Message.error(e.getReason()));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-box-width",
                adapter.require(propertyTypeRegistry).format(widthProperty.getType(), value)));
        return Command.SINGLE_SUCCESS;
    }

    private int setHeight(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        float value = adapter.getFloat(context, "height");
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
        Property<Float> heightProperty = properties.getOrNull(DisplayPropertyTypes.BOX_HEIGHT);
        if (heightProperty == null) {
            source.sendMessage(Message.error("easyarmorstands.error.box-unsupported"));
            return 0;
        }
        Property<Float> widthProperty = properties.getOrNull(DisplayPropertyTypes.BOX_WIDTH);
        try {
            heightProperty.setValue(value);
            if (widthProperty != null && widthProperty.getValue() == 0f) {
                widthProperty.setValue(value);
            }
        } catch (ValueChangeException e) {
            source.sendMessage(Message.error(e.getReason()));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-box-height",
                adapter.require(propertyTypeRegistry).format(heightProperty.getType(), value)));
        return Command.SINGLE_SUCCESS;
    }

    private int remove(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));

        int success = 0;
        ValueChangeException failure = null;
        Property<Float> widthProperty = properties.getOrNull(DisplayPropertyTypes.BOX_WIDTH);
        Property<Float> heightProperty = properties.getOrNull(DisplayPropertyTypes.BOX_HEIGHT);
        if (widthProperty == null && heightProperty == null) {
            source.sendMessage(Message.error("easyarmorstands.error.box-unsupported"));
            return 0;
        }

        for (Property<Float> property : Arrays.asList(widthProperty, heightProperty)) {
            if (property != null) {
                try {
                    property.setValue(0f);
                    success++;
                } catch (ValueChangeException e) {
                    failure = e;
                }
            }
        }

        if (success == 0) {
            source.sendMessage(Message.error(failure != null ? failure.getReason() : Message.component("easyarmorstands.error.cannot-change")));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.removed-box"));
        return Command.SINGLE_SUCCESS;
    }
}
