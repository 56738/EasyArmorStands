package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.ArmorStandPropertyTypes;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import net.kyori.adventure.text.Component;

public class CanTickCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;

    public CanTickCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("cantick")
                .requires(selectionResolver.propertyPermission(ArmorStandPropertyTypes.CAN_TICK))
                .then(RequiredArgumentBuilder.<S, Boolean>argument("value", BoolArgumentType.bool())
                        .executes(this::run));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.cantick");
    }

    private int run(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        boolean canTick = BoolArgumentType.getBool(context, "value");
        PropertyContainer properties = selectionResolver.properties(context, selectionResolver.selection(context));
        Property<Boolean> property = properties.getOrNull(ArmorStandPropertyTypes.CAN_TICK);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.can-tick-unsupported-entity"));
            return 0;
        }
        if (!property.setValue(canTick)) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-change"));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-can-tick",
                property.getType().getValueComponent(canTick)));
        return Command.SINGLE_SUCCESS;
    }
}
