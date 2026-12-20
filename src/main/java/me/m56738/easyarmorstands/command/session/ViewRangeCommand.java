package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.PropertyFormatter;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.reference.Reference;
import net.kyori.adventure.text.Component;

public class ViewRangeCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;
    private final Reference<PropertyFormatter> propertyFormatter;

    public ViewRangeCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver, Reference<PropertyFormatter> propertyFormatter) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
        this.propertyFormatter = propertyFormatter;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("viewrange")
                .requires(selectionResolver.propertyPermission(DisplayPropertyTypes.VIEW_RANGE))
                .then(adapter.floatArgument("value")
                        .executes(this::run));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.view-range");
    }

    private int run(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        float value = adapter.getFloat(context, "value");
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
        Property<Float> property = properties.getOrNull(DisplayPropertyTypes.VIEW_RANGE);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.view-range-unsupported"));
            return 0;
        }
        if (!property.setValue(value)) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-change"));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-view-range",
                adapter.require(propertyFormatter).format(property.getType(), value)));
        return Command.SINGLE_SUCCESS;
    }
}
