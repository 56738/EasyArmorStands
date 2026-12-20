package me.m56738.easyarmorstands.command.global;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.Entity;
import me.m56738.easyarmorstands.platform.reference.Reference;
import net.kyori.adventure.text.Component;

import java.util.Collection;

public class UnregisterCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final Reference<EasyArmorStandsCommon> common;

    public UnregisterCommand(CommandAdapter<S> adapter, Reference<EasyArmorStandsCommon> common) {
        this.adapter = adapter;
        this.common = common;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("unregister")
                .requires(adapter.permission(Permissions.REGISTER))
                .then(adapter.entitiesArgument("entity")
                        .executes(this::run));
    }

    private int run(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        EasyArmorStandsCommon common = adapter.require(this.common);
        Collection<Entity> entities = adapter.getEntities(context, "entity");
        int count = 0;
        for (Entity entity : entities) {
            if (common.getEntityElementProvider(entity) != null) {
                common.setEntityElementProvider(entity, null);
                count++;
            }
        }
        if (count > 1) {
            source.sendMessage(Message.success("easyarmorstands.success.entity-unregistered.multiple", Component.text(count)));
        } else if (count == 1) {
            source.sendMessage(Message.success("easyarmorstands.success.entity-unregistered"));
        } else {
            source.sendMessage(Message.error("easyarmorstands.error.entity-not-found"));
        }
        return count;
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.register");
    }
}
