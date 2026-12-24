package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.PropertyPermissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.reference.Reference;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.Optional;

public class NameCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;
    private final Reference<PropertyTypeRegistryImpl> propertyTypeRegistry;

    public NameCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver, Reference<PropertyTypeRegistryImpl> propertyTypeRegistry) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
        this.propertyTypeRegistry = propertyTypeRegistry;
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
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
        Property<Optional<Component>> property = properties.getOrNull(EntityPropertyTypes.CUSTOM_NAME);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.name-unsupported"));
            return 0;
        }
        Component text = property.getValue().orElse(null);
        source.sendMessage(Message.editableText(adapter.require(propertyTypeRegistry).name(EntityPropertyTypes.CUSTOM_NAME), text, "/eas name set"));
        return Command.SINGLE_SUCCESS;
    }

    private int set(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        Component name = EasyArmorStandsCommon.miniMessage().deserialize(adapter.getString(context, "value"));
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
        Property<Optional<Component>> nameProperty = properties.getOrNull(EntityPropertyTypes.CUSTOM_NAME);
        if (nameProperty == null) {
            source.sendMessage(Message.error("easyarmorstands.error.name-unsupported"));
            return 0;
        }
        Property<Boolean> nameVisibleProperty = properties.getOrNull(EntityPropertyTypes.CUSTOM_NAME_VISIBLE);
        boolean hadName = nameProperty.getValue().isPresent();
        try {
            nameProperty.setValue(Optional.of(name));
            if (!hadName && nameVisibleProperty != null) {
                nameVisibleProperty.setValue(true);
            }
        } catch (ValueChangeException e) {
            source.sendMessage(Message.error(e.getReason()));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-name", name.colorIfAbsent(NamedTextColor.WHITE)));
        return Command.SINGLE_SUCCESS;
    }

    private int clear(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
        Property<Optional<Component>> nameProperty = properties.getOrNull(EntityPropertyTypes.CUSTOM_NAME);
        if (nameProperty == null) {
            source.sendMessage(Message.error("easyarmorstands.error.name-unsupported"));
            return 0;
        }
        Property<Boolean> nameVisibleProperty = properties.getOrNull(EntityPropertyTypes.CUSTOM_NAME_VISIBLE);
        try {
            nameProperty.setValue(Optional.empty());
            if (nameVisibleProperty != null) {
                nameVisibleProperty.setValue(false);
            }
        } catch (ValueChangeException e) {
            source.sendMessage(Message.error(e.getReason()));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.removed-name"));
        return Command.SINGLE_SUCCESS;
    }

    private int setVisible(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        boolean visible = adapter.getBoolean(context, "value");
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
        Property<Boolean> property = properties.getOrNull(EntityPropertyTypes.CUSTOM_NAME_VISIBLE);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.name-unsupported"));
            return 0;
        }
        try {
            property.setValue(visible);
        } catch (ValueChangeException e) {
            source.sendMessage(Message.error(e.getReason()));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-name-visibility", adapter.require(propertyTypeRegistry).format(property.getType(), visible)));
        return Command.SINGLE_SUCCESS;
    }
}
