package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.PropertyPermissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.Optional;

public class NameCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SessionCommandHelper<S> helper;

    public NameCommand(CommandAdapter<S> adapter, SessionCommandHelper<S> helper) {
        this.adapter = adapter;
        this.helper = helper;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("name")
                .requires(adapter.permission(PropertyPermissions.NAME))
                .executes(this::show)
                .then(adapter.literal("set")
                        .then(adapter.greedyStringArgument("value")
                                .executes(this::set)))
                .then(adapter.literal("clear")
                        .executes(this::clear))
                .then(adapter.literal("visible")
                        .requires(adapter.permission(PropertyPermissions.NAME_VISIBLE))
                        .then(adapter.booleanArgument("value")
                                .executes(this::setVisible)));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.name");
    }

    private int show(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PropertyContainer properties = helper.properties(source);
        Property<Optional<Component>> property = properties.getOrNull(EntityPropertyTypes.CUSTOM_NAME);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.name-unsupported"));
            return 0;
        }
        Component text = property.getValue().orElse(null);
        source.sendMessage(Message.editableText(property.getDefinition().getName(), text, "/eas name set"));
        return Command.SINGLE_SUCCESS;
    }

    private int set(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        Component name = EasyArmorStandsCommon.miniMessage().deserialize(adapter.getString(context, "value"));
        PropertyContainer properties = helper.properties(source);
        Property<Optional<Component>> nameProperty = properties.getOrNull(EntityPropertyTypes.CUSTOM_NAME);
        if (nameProperty == null) {
            source.sendMessage(Message.error("easyarmorstands.error.name-unsupported"));
            return 0;
        }
        Property<Boolean> nameVisibleProperty = properties.getOrNull(EntityPropertyTypes.CUSTOM_NAME_VISIBLE);
        boolean hadName = nameProperty.getValue().isPresent();
        helper.performChange(source, writer -> {
            writer.set(nameProperty, Optional.of(name));
            if (!hadName && nameVisibleProperty != null) {
                writer.set(nameVisibleProperty, true);
            }
        });
        source.sendMessage(Message.success("easyarmorstands.success.changed-name", name.colorIfAbsent(NamedTextColor.WHITE)));
        return Command.SINGLE_SUCCESS;
    }

    private int clear(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PropertyContainer properties = helper.properties(source);
        Property<Optional<Component>> nameProperty = properties.getOrNull(EntityPropertyTypes.CUSTOM_NAME);
        if (nameProperty == null) {
            source.sendMessage(Message.error("easyarmorstands.error.name-unsupported"));
            return 0;
        }
        Property<Boolean> nameVisibleProperty = properties.getOrNull(EntityPropertyTypes.CUSTOM_NAME_VISIBLE);
        helper.performChange(source, writer -> {
            writer.set(nameProperty, Optional.empty());
            if (nameVisibleProperty != null) {
                writer.set(nameVisibleProperty, false);
            }
        });
        source.sendMessage(Message.success("easyarmorstands.success.removed-name"));
        return Command.SINGLE_SUCCESS;
    }

    private int setVisible(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        boolean visible = adapter.getBoolean(context, "value");
        PropertyContainer properties = helper.properties(source);
        Property<Boolean> property = properties.getOrNull(EntityPropertyTypes.CUSTOM_NAME_VISIBLE);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.name-unsupported"));
            return 0;
        }
        helper.performChange(source, property, visible);
        source.sendMessage(Message.success("easyarmorstands.success.changed-name-visibility", property.getDefinition().getFormatter().format(visible)));
        return Command.SINGLE_SUCCESS;
    }
}
