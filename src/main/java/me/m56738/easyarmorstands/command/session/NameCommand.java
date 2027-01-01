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

import java.util.Optional;

import static me.m56738.easyarmorstands.command.Subcommand.subcommand;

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
                .requires(adapter.anyPermission(PropertyPermissions.NAME, PropertyPermissions.NAME_VISIBLE))
                .executes(this::show)
                .then(adapter.literal("set")
                        .requires(adapter.permission(PropertyPermissions.NAME))
                        .then(adapter.greedyStringArgument("value")
                                .executes(subcommand("easyarmorstands.command.description.name.set", this::set))))
                .then(adapter.literal("clear")
                        .requires(adapter.permission(PropertyPermissions.NAME))
                        .executes(subcommand("easyarmorstands.command.description.name.clear", this::clear)))
                .then(adapter.literal("visible")
                        .requires(adapter.permission(PropertyPermissions.NAME_VISIBLE))
                        .then(adapter.booleanArgument("value")
                                .executes(subcommand("easyarmorstands.command.description.name.visible", this::setVisible))));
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
        return helper.performChange(source, writer -> {
            writer.set(nameProperty, Optional.of(name));
            if (!hadName && nameVisibleProperty != null) {
                writer.set(nameVisibleProperty, true);
            }
        });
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
        return helper.performChange(source, writer -> {
            writer.set(nameProperty, Optional.empty());
            if (nameVisibleProperty != null) {
                writer.set(nameVisibleProperty, false);
            }
        });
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
        return helper.performChange(source, property, visible);
    }
}
