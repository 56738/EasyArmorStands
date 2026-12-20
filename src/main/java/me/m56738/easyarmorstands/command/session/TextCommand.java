package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.TextDisplayPropertyTypes;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.color.ARGBColor;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;

import java.util.Optional;

public class TextCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;

    public TextCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("text")
                .requires(selectionResolver.propertyPermission(TextDisplayPropertyTypes.TEXT))
                .executes(this::show)
                .then(LiteralArgumentBuilder.<S>literal("set")
                        .then(RequiredArgumentBuilder.<S, String>argument("value", StringArgumentType.greedyString())
                                .executes(this::set)))
                .then(LiteralArgumentBuilder.<S>literal("width")
                        .requires(selectionResolver.propertyPermission(TextDisplayPropertyTypes.LINE_WIDTH))
                        .then(RequiredArgumentBuilder.<S, Integer>argument("value", IntegerArgumentType.integer())
                                .executes(this::setWidth)))
                .then(LiteralArgumentBuilder.<S>literal("background")
                        .requires(selectionResolver.propertyPermission(TextDisplayPropertyTypes.BACKGROUND))
                        .then(LiteralArgumentBuilder.<S>literal("reset")
                                .executes(this::resetBackground))
                        .then(LiteralArgumentBuilder.<S>literal("none")
                                .executes(this::hideBackground))
                        .then(LiteralArgumentBuilder.<S>literal("color")
                                .then(adapter.namedColorArgument("name")
                                        .executes(context -> setBackgroundColor(context, adapter.getNamedColor(context, "name"))))
                                .then(adapter.hexColorArgument("hex")
                                        .executes(context -> setBackgroundColor(context, adapter.getHexColor(context, "hex")))))
                        .then(LiteralArgumentBuilder.<S>literal("alpha")
                                .then(RequiredArgumentBuilder.<S, Integer>argument("value", IntegerArgumentType.integer(0, 255))
                                        .executes(this::setBackgroundAlpha))));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.text");
    }

    private int show(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        Element element = selectionResolver.element(context);
        Property<Component> property = element.getProperties().getOrNull(TextDisplayPropertyTypes.TEXT);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.text-unsupported"));
            return 0;
        }
        source.sendMessage(Message.editableText(TextDisplayPropertyTypes.TEXT.getName(), property.getValue(), "/eas text set"));
        return Command.SINGLE_SUCCESS;
    }

    private int set(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        Component value = EasyArmorStandsCommon.miniMessage().deserialize(StringArgumentType.getString(context, "value"));
        PropertyContainer properties = selectionResolver.properties(context, selectionResolver.selection(context));
        Property<Component> property = properties.getOrNull(TextDisplayPropertyTypes.TEXT);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.text-unsupported"));
            return 0;
        }
        if (!property.setValue(value)) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-change"));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-text",
                property.getType().getValueComponent(value)));
        return Command.SINGLE_SUCCESS;
    }

    private int setWidth(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        int value = IntegerArgumentType.getInteger(context, "value");
        PropertyContainer properties = selectionResolver.properties(context, selectionResolver.selection(context));
        Property<Integer> property = properties.getOrNull(TextDisplayPropertyTypes.LINE_WIDTH);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.text-line-width-unsupported"));
            return 0;
        }
        if (!property.setValue(value)) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-change"));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-text-line-width",
                property.getType().getValueComponent(value)));
        return Command.SINGLE_SUCCESS;
    }

    private int resetBackground(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        PropertyContainer properties = selectionResolver.properties(context, selectionResolver.selection(context));
        Property<Optional<ARGBColor>> property = properties.getOrNull(TextDisplayPropertyTypes.BACKGROUND);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.text-background-unsupported"));
            return 0;
        }
        Optional<ARGBColor> value = Optional.empty();
        if (!property.setValue(value)) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-change"));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-text-background",
                property.getType().getValueComponent(value)));
        return Command.SINGLE_SUCCESS;
    }

    private int hideBackground(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        PropertyContainer properties = selectionResolver.properties(context, selectionResolver.selection(context));
        Property<Optional<ARGBColor>> property = properties.getOrNull(TextDisplayPropertyTypes.BACKGROUND);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.text-background-unsupported"));
            return 0;
        }
        Optional<ARGBColor> value = Optional.of(ARGBColor.of(0));
        if (!property.setValue(value)) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-change"));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-text-background",
                property.getType().getValueComponent(value)));
        return Command.SINGLE_SUCCESS;
    }

    private int setBackgroundColor(CommandContext<S> context, TextColor color) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        PropertyContainer properties = selectionResolver.properties(context, selectionResolver.selection(context));
        Property<Optional<ARGBColor>> property = properties.getOrNull(TextDisplayPropertyTypes.BACKGROUND);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.text-background-unsupported"));
            return 0;
        }
        Optional<ARGBColor> value = Optional.of(ARGBColor.of(0xFF000000 | color.value()));
        if (!property.setValue(value)) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-change"));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-text-background",
                property.getType().getValueComponent(value)));
        return Command.SINGLE_SUCCESS;
    }

    private int setBackgroundAlpha(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        int alpha = IntegerArgumentType.getInteger(context, "value");
        PropertyContainer properties = selectionResolver.properties(context, selectionResolver.selection(context));
        Property<Optional<ARGBColor>> property = properties.getOrNull(TextDisplayPropertyTypes.BACKGROUND);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.text-background-unsupported"));
            return 0;
        }
        Optional<ARGBColor> oldValue = property.getValue();
        if (oldValue.isEmpty()) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-change"));
            return 0;
        }
        Optional<ARGBColor> value = oldValue.map(v -> v.withAlpha(alpha));
        if (!property.setValue(value)) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-change"));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-text-background-alpha",
                Component.text(alpha)));
        return Command.SINGLE_SUCCESS;
    }
}
