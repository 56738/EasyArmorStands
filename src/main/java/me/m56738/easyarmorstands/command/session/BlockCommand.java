package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.BlockDisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.PropertyFormatter;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.api.block.BlockData;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.reference.Reference;
import net.kyori.adventure.text.Component;

public class BlockCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;
    private final Reference<PropertyFormatter> propertyFormatter;

    public BlockCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver, Reference<PropertyFormatter> propertyFormatter) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
        this.propertyFormatter = propertyFormatter;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("block")
                .requires(selectionResolver.propertyPermission(BlockDisplayPropertyTypes.BLOCK))
                .executes(this::show)
                .then(adapter.blockDataArgument("value")
                        .executes(this::set));
    }

    @Override
    public Component description() {
        return Message.component("easyarmorstands.command.description.set-property", BlockDisplayPropertyTypes.BLOCK.getName());
    }

    private int show(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
        Property<BlockData> property = properties.getOrNull(BlockDisplayPropertyTypes.BLOCK);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.property-not-supported"));
            return 0;
        }
        PropertyType<BlockData> type = property.getType();
        BlockData value = property.getValue();
        source.sendMessage(Message.editableValue(
                type.getName(),
                adapter.require(propertyFormatter).format(type, value),
                "/eas block " + adapter.require(propertyFormatter).formatAsString(type, value)));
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
        if (!property.setValue(value)) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-change"));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-property",
                property.getType().getName(),
                adapter.require(propertyFormatter).format(property.getType(), value)));
        return Command.SINGLE_SUCCESS;
    }
}
