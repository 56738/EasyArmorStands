package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.TextDisplayPropertyTypes;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.PropertyPermissions;
import me.m56738.easyarmorstands.platform.api.color.ARGBColor;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;

import java.util.Optional;

import static me.m56738.easyarmorstands.command.Subcommand.subcommand;

public class TextCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SessionCommandHelper<S> helper;

    public TextCommand(CommandAdapter<S> adapter, SessionCommandHelper<S> helper) {
        this.adapter = adapter;
        this.helper = helper;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("text")
                .requires(adapter.anyPermission(
                        PropertyPermissions.DISPLAY_TEXT,
                        PropertyPermissions.DISPLAY_TEXT_BACKGROUND,
                        PropertyPermissions.DISPLAY_TEXT_LINE_WIDTH))
                .executes(this::show)
                .then(adapter.literal("set")
                        .requires(adapter.permission(PropertyPermissions.DISPLAY_TEXT))
                        .then(adapter.greedyStringArgument("value")
                                .executes(subcommand("easyarmorstands.command.description.text.set", this::set))))
                .then(adapter.literal("width")
                        .requires(adapter.permission(PropertyPermissions.DISPLAY_TEXT_LINE_WIDTH))
                        .then(adapter.integerArgument("value")
                                .executes(subcommand("easyarmorstands.command.description.text.width", this::setWidth))))
                .then(adapter.literal("background")
                        .requires(adapter.permission(PropertyPermissions.DISPLAY_TEXT_BACKGROUND))
                        .then(adapter.literal("reset")
                                .executes(subcommand("easyarmorstands.command.description.text.background.reset", this::resetBackground)))
                        .then(adapter.literal("none")
                                .executes(subcommand("easyarmorstands.command.description.text.background.none", this::hideBackground)))
                        .then(adapter.literal("color")
                                .then(adapter.namedColorArgument("name")
                                        .executes(subcommand("easyarmorstands.command.description.text.background.color", context -> setBackgroundColor(context, adapter.getNamedColor(context, "name")))))
                                .then(adapter.hexColorArgument("hex")
                                        .executes(subcommand("easyarmorstands.command.description.text.background.color", context -> setBackgroundColor(context, adapter.getHexColor(context, "hex"))))))
                        .then(adapter.literal("alpha")
                                .then(adapter.integerArgument("value", 0, 255)
                                        .executes(subcommand("easyarmorstands.command.description.text.background.alpha", this::setBackgroundAlpha)))));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.text");
    }

    private int show(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        Element element = helper.element(source);
        Property<Component> property = element.getProperties().getOrNull(TextDisplayPropertyTypes.TEXT);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.text-unsupported"));
            return 0;
        }
        source.sendMessage(Message.editableText(property.getDefinition().getName(), property.getValue(), "/eas text set"));
        return Command.SINGLE_SUCCESS;
    }

    private int set(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        Component value = EasyArmorStandsCommon.miniMessage().deserialize(adapter.getString(context, "value"));
        PropertyContainer properties = helper.properties(source);
        Property<Component> property = properties.getOrNull(TextDisplayPropertyTypes.TEXT);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.text-unsupported"));
            return 0;
        }
        return helper.performChange(source, property, value);
    }

    private int setWidth(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        int value = adapter.getInteger(context, "value");
        PropertyContainer properties = helper.properties(source);
        Property<Integer> property = properties.getOrNull(TextDisplayPropertyTypes.LINE_WIDTH);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.text-line-width-unsupported"));
            return 0;
        }
        return helper.performChange(source, property, value);
    }

    private int resetBackground(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PropertyContainer properties = helper.properties(source);
        Property<Optional<ARGBColor>> property = properties.getOrNull(TextDisplayPropertyTypes.BACKGROUND);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.text-background-unsupported"));
            return 0;
        }
        Optional<ARGBColor> value = Optional.empty();
        return helper.performChange(source, property, value);
    }

    private int hideBackground(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PropertyContainer properties = helper.properties(source);
        Property<Optional<ARGBColor>> property = properties.getOrNull(TextDisplayPropertyTypes.BACKGROUND);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.text-background-unsupported"));
            return 0;
        }
        Optional<ARGBColor> value = Optional.of(ARGBColor.of(0));
        return helper.performChange(source, property, value);
    }

    private int setBackgroundColor(CommandContext<S> context, TextColor color) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PropertyContainer properties = helper.properties(source);
        Property<Optional<ARGBColor>> property = properties.getOrNull(TextDisplayPropertyTypes.BACKGROUND);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.text-background-unsupported"));
            return 0;
        }
        Optional<ARGBColor> value = Optional.of(ARGBColor.of(0xFF000000 | color.value()));
        return helper.performChange(source, property, value);
    }

    private int setBackgroundAlpha(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        int alpha = adapter.getInteger(context, "value");
        PropertyContainer properties = helper.properties(source);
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
        return helper.performChange(source, property, value);
    }
}
