package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.ArmorStandPropertyTypes;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.PropertyPermissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import net.kyori.adventure.text.Component;

public class CanTickCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SessionCommandHelper<S> helper;

    public CanTickCommand(CommandAdapter<S> adapter, SessionCommandHelper<S> helper) {
        this.adapter = adapter;
        this.helper = helper;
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
        PropertyContainer properties = helper.properties(source);
        Property<Boolean> property = properties.getOrNull(ArmorStandPropertyTypes.CAN_TICK);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.can-tick-unsupported-entity"));
            return 0;
        }
        helper.performChange(source, property, canTick);
        source.sendMessage(Message.success("easyarmorstands.success.changed-can-tick",
                property.getDefinition().getFormatter().format(canTick)));
        return Command.SINGLE_SUCCESS;
    }
}
