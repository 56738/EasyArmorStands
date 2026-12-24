package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.BlockDisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.PropertyPermissions;
import me.m56738.easyarmorstands.platform.api.block.BlockData;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.reference.Reference;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import net.kyori.adventure.text.Component;

public class BlockCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;
    private final Reference<PropertyTypeRegistryImpl> propertyTypeRegistry;

    public BlockCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver, Reference<PropertyTypeRegistryImpl> propertyTypeRegistry) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
        this.propertyTypeRegistry = propertyTypeRegistry;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("block")
                .requires(adapter.permission(PropertyPermissions.DISPLAY_BLOCK))
                .executes(this::show)
                .then(adapter.blockDataArgument("value")
                        .executes(this::set));
    }

    @Override
    public Component description() {
        return Message.component("easyarmorstands.command.description.set-property", Component.translatable("easyarmorstands.property.block-display.block.name"));
    }

    private int show(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
        Property<BlockData> property = properties.getOrNull(BlockDisplayPropertyTypes.BLOCK);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.property-not-supported"));
            return 0;
        }
        PropertyTypeRegistryImpl registry = adapter.require(propertyTypeRegistry);
        PropertyType<BlockData> type = property.getType();
        BlockData value = property.getValue();
        source.sendMessage(Message.editableValue(
                registry.name(type),
                registry.format(type, value),
                "/eas block " + registry.formatAsString(type, value)));
        return Command.SINGLE_SUCCESS;
    }

    private int set(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        BlockData value = adapter.getBlockData(context, "value");
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
        Property<BlockData> property = properties.getOrNull(BlockDisplayPropertyTypes.BLOCK);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.property-not-supported"));
            return 0;
        }
        try {
            property.setValue(value);
        } catch (ValueChangeException e) {
            source.sendMessage(Message.error(e.getReason()));
            return 0;
        }
        properties.commit();
        PropertyTypeRegistryImpl registry = adapter.require(propertyTypeRegistry);
        source.sendMessage(Message.success("easyarmorstands.success.changed-property",
                registry.name(property.getType()),
                registry.format(property.getType(), value)));
        return Command.SINGLE_SUCCESS;
    }
}
