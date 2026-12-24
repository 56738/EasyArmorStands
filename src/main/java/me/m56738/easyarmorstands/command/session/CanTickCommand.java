package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.ArmorStandPropertyTypes;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.PropertyPermissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.reference.Reference;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import net.kyori.adventure.text.Component;

public class CanTickCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;
    private final Reference<PropertyTypeRegistryImpl> propertyTypeRegistry;

    public CanTickCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver, Reference<PropertyTypeRegistryImpl> propertyTypeRegistry) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
        this.propertyTypeRegistry = propertyTypeRegistry;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("cantick")
                .requires(adapter.permission(PropertyPermissions.ARMOR_STAND_CAN_TICK))
                .then(adapter.booleanArgument("value")
                        .executes(this::run));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.cantick");
    }

    private int run(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        boolean canTick = adapter.getBoolean(context, "value");
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
        Property<Boolean> property = properties.getOrNull(ArmorStandPropertyTypes.CAN_TICK);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.can-tick-unsupported-entity"));
            return 0;
        }
        try {
            property.setValue(canTick);
        } catch (ValueChangeException e) {
            source.sendMessage(Message.error(e.getReason()));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-can-tick",
                adapter.require(propertyTypeRegistry).format(property.getType(), canTick)));
        return Command.SINGLE_SUCCESS;
    }
}
