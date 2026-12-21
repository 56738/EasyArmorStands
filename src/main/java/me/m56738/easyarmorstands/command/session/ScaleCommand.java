package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.tool.ScaleTool;
import me.m56738.easyarmorstands.api.editor.tool.ScaleToolSession;
import me.m56738.easyarmorstands.api.editor.tool.ToolContext;
import me.m56738.easyarmorstands.api.editor.tool.ToolProvider;
import me.m56738.easyarmorstands.api.element.EditableElement;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.reference.Reference;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import me.m56738.easyarmorstands.util.Util;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.Locale;

public class ScaleCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;
    private final Reference<PropertyTypeRegistryImpl> propertyTypeRegistry;

    public ScaleCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver, Reference<PropertyTypeRegistryImpl> propertyTypeRegistry) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
        this.propertyTypeRegistry = propertyTypeRegistry;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        LiteralArgumentBuilder<S> builder = adapter.literal("scale")
                .then(adapter.doubleArgument("value")
                        .requires(selectionResolver.propertyPermission(EntityPropertyTypes.SCALE))
                        .executes(this::run));
        for (Axis axis : Axis.values()) {
            builder.then(adapter.literal(axis.getName().toLowerCase(Locale.ROOT))
                    .requires(selectionResolver.propertyPermission(DisplayPropertyTypes.SCALE))
                    .executes(context -> showAxis(context, axis))
                    .then(adapter.floatArgument("value", 0)
                            .executes(context -> setAxis(context, axis))));
        }
        return builder;
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.scale.set");
    }

    private int run(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        double value = adapter.getDouble(context, "value");
        Element element = selectionResolver.element(source);
        ScaleTool scaleTool = null;
        if (element instanceof EditableElement editableElement) {
            PropertyContainer properties = selectionResolver.properties(source, element);
            ToolProvider tools = editableElement.getTools(properties);
            scaleTool = tools.scale(ToolContext.of(tools.getPosition(), tools.getRotation()));
        }
        if (scaleTool == null) {
            source.sendMessage(Message.error("easyarmorstands.error.scale-unsupported"));
            return 0;
        }
        ScaleToolSession toolSession = scaleTool.start();
        try {
            toolSession.setValue(value);
        } catch (ValueChangeException e) {
            try {
                toolSession.revert();
            } catch (ValueChangeException ignored) {
            }
            source.sendMessage(Message.error(e.getReason()));
            return 0;
        }
        toolSession.commit(toolSession.getDescription());
        source.sendMessage(Message.success("easyarmorstands.success.changed-scale", Util.formatScale(value)));
        return Command.SINGLE_SUCCESS;
    }

    private int showAxis(CommandContext<S> context, Axis axis) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
        Property<Vector3fc> property = properties.getOrNull(DisplayPropertyTypes.SCALE);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.scale-unsupported"));
            return 0;
        }
        float value = axis.getValue(property.getValue());
        source.sendMessage(Message.editableValue(
                adapter.require(propertyTypeRegistry).name(property.getType())
                        .append(Component.space())
                        .append(Component.text(axis.getName(), TextColor.color(axis.getColor()))),
                Util.formatScale(value),
                "/eas scale " + axis.getName().toLowerCase(Locale.ROOT) + " " + value));
        return Command.SINGLE_SUCCESS;
    }

    private int setAxis(CommandContext<S> context, Axis axis) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        float value = adapter.getFloat(context, "value");
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
        Property<Vector3fc> property = properties.getOrNull(DisplayPropertyTypes.SCALE);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.scale-unsupported"));
            return 0;
        }
        Vector3f scale = new Vector3f(property.getValue());
        axis.setValue(scale, value);
        try {
            property.setValue(scale);
        } catch (ValueChangeException e) {
            source.sendMessage(Message.error(e.getReason()));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-scale.axis",
                Component.text(axis.getName()), Util.formatScale(value)));
        return Command.SINGLE_SUCCESS;
    }
}
