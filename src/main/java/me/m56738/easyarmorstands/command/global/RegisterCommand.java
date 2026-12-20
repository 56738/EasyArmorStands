package me.m56738.easyarmorstands.command.global;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.element.EntityElementProvider;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.element.EntityElementProviderRegistryImpl;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.Entity;
import me.m56738.easyarmorstands.platform.reference.Reference;
import net.kyori.adventure.text.Component;

import java.util.Collection;

public class RegisterCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final Reference<EntityElementProviderRegistryImpl> entityElementProviderRegistry;

    public RegisterCommand(CommandAdapter<S> adapter, Reference<EntityElementProviderRegistryImpl> entityElementProviderRegistry) {
        this.adapter = adapter;
        this.entityElementProviderRegistry = entityElementProviderRegistry;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("register")
                .requires(adapter.permission(Permissions.REGISTER))
                .then(adapter.entitiesArgument("entity")
                        .executes(this::run));
    }

    private int run(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        EntityElementProviderRegistryImpl entityElementProviderRegistry = adapter.require(this.entityElementProviderRegistry);
        Collection<Entity> entities = adapter.getEntities(context, "entity");
        int count = 0;
        for (Entity entity : entities) {
            EntityElementProvider provider = entityElementProviderRegistry.registerEntity(entity);
            if (provider != null) {
                count++;
            }
        }
        if (count > 1) {
            source.sendMessage(Message.success("easyarmorstands.success.entity-registered.multiple", Component.text(count)));
        } else if (count == 1) {
            source.sendMessage(Message.success("easyarmorstands.success.entity-registered"));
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
