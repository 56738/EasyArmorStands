package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.TextDisplayPropertyTypes;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.PropertyPermissions;
import me.m56738.easyarmorstands.platform.api.color.ARGBColor;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.reference.Reference;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;

import java.util.Optional;

public class TextCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;
    private final Reference<PropertyTypeRegistryImpl> propertyTypeRegistry;

    public TextCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver, Reference<PropertyTypeRegistryImpl> propertyTypeRegistry) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
        this.propertyTypeRegistry = propertyTypeRegistry;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("text")
                .requires(adapter.permission(PropertyPermissions.DISPLAY_TEXT))
                .executes(this::show)
                .then(adapter.literal("set")
                        .then(adapter.greedyStringArgument("value")
                                .executes(this::set)))
                .then(adapter.literal("width")
                        .requires(adapter.permission(PropertyPermissions.DISPLAY_TEXT_LINE_WIDTH))
                        .then(adapter.integerArgument("value")
                                .executes(this::setWidth)))
                .then(adapter.literal("background")
                        .requires(adapter.permission(PropertyPermissions.DISPLAY_TEXT_BACKGROUND))
                        .then(adapter.literal("reset")
                                .executes(this::resetBackground))
                        .then(adapter.literal("none")
                                .executes(this::hideBackground))
                        .then(adapter.literal("color")
                                .then(adapter.namedColorArgument("name")
                                        .executes(context -> setBackgroundColor(context, adapter.getNamedColor(context, "name"))))
                                .then(adapter.hexColorArgument("hex")
                                        .executes(context -> setBackgroundColor(context, adapter.getHexColor(context, "hex")))))
                        .then(adapter.literal("alpha")
                                .then(adapter.integerArgument("value", 0, 255)
                                        .executes(this::setBackgroundAlpha))));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.text");
    }

    private int show(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        Element element = selectionResolver.element(source);
        Property<Component> property = element.getProperties().getOrNull(TextDisplayPropertyTypes.TEXT);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.text-unsupported"));
            return 0;
        }
        source.sendMessage(Message.editableText(adapter.require(propertyTypeRegistry).name(TextDisplayPropertyTypes.TEXT), property.getValue(), "/eas text set"));
        return Command.SINGLE_SUCCESS;
    }

    private int set(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        Component value = EasyArmorStandsCommon.miniMessage().deserialize(adapter.getString(context, "value"));
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
        Property<Component> property = properties.getOrNull(TextDisplayPropertyTypes.TEXT);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.text-unsupported"));
            return 0;
        }
        try {
            property.setValue(value);
        } catch (ValueChangeException e) {
            source.sendMessage(Message.error(e.getReason()));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-text",
                adapter.require(propertyTypeRegistry).format(property.getType(), value)));
        return Command.SINGLE_SUCCESS;
    }

    private int setWidth(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        int value = adapter.getInteger(context, "value");
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
        Property<Integer> property = properties.getOrNull(TextDisplayPropertyTypes.LINE_WIDTH);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.text-line-width-unsupported"));
            return 0;
        }
        try {
            property.setValue(value);
        } catch (ValueChangeException e) {
            source.sendMessage(Message.error(e.getReason()));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-text-line-width",
                adapter.require(propertyTypeRegistry).format(property.getType(), value)));
        return Command.SINGLE_SUCCESS;
    }

    private int resetBackground(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
        Property<Optional<ARGBColor>> property = properties.getOrNull(TextDisplayPropertyTypes.BACKGROUND);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.text-background-unsupported"));
            return 0;
        }
        Optional<ARGBColor> value = Optional.empty();
        try {
            property.setValue(value);
        } catch (ValueChangeException e) {
            source.sendMessage(Message.error(e.getReason()));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-text-background",
                adapter.require(propertyTypeRegistry).format(property.getType(), value)));
        return Command.SINGLE_SUCCESS;
    }

    private int hideBackground(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
        Property<Optional<ARGBColor>> property = properties.getOrNull(TextDisplayPropertyTypes.BACKGROUND);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.text-background-unsupported"));
            return 0;
        }
        Optional<ARGBColor> value = Optional.of(ARGBColor.of(0));
        try {
            property.setValue(value);
        } catch (ValueChangeException e) {
            source.sendMessage(Message.error(e.getReason()));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-text-background",
                adapter.require(propertyTypeRegistry).format(property.getType(), value)));
        return Command.SINGLE_SUCCESS;
    }

    private int setBackgroundColor(CommandContext<S> context, TextColor color) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
        Property<Optional<ARGBColor>> property = properties.getOrNull(TextDisplayPropertyTypes.BACKGROUND);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.text-background-unsupported"));
            return 0;
        }
        Optional<ARGBColor> value = Optional.of(ARGBColor.of(0xFF000000 | color.value()));
        try {
            property.setValue(value);
        } catch (ValueChangeException e) {
            source.sendMessage(Message.error(e.getReason()));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-text-background",
                adapter.require(propertyTypeRegistry).format(property.getType(), value)));
        return Command.SINGLE_SUCCESS;
    }

    private int setBackgroundAlpha(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        int alpha = adapter.getInteger(context, "value");
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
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
        try {
            property.setValue(value);
        } catch (ValueChangeException e) {
            source.sendMessage(Message.error(e.getReason()));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-text-background-alpha",
                Component.text(alpha)));
        return Command.SINGLE_SUCCESS;
    }
}
