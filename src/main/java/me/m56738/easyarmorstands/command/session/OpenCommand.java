package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.EntityElementResolver;
import me.m56738.easyarmorstands.api.element.MenuElement;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.Entity;
import me.m56738.easyarmorstands.platform.entity.Player;
import me.m56738.easyarmorstands.platform.reference.Reference;
import net.kyori.adventure.text.Component;

public class OpenCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;
    private final Reference<EntityElementResolver> entityElementResolver;

    public OpenCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver, Reference<EntityElementResolver> entityElementResolver) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
        this.entityElementResolver = entityElementResolver;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("open")
                .requires(adapter.permission(Permissions.OPEN))
                .executes(this::openSelected)
                .then(adapter.entityArgument("entity")
                        .executes(this::openEntity));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.open");
    }

    private int openSelected(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        Player player = adapter.requireExecutorPlayer(source);
        Element element = selectionResolver.element(context);
        if (!(element instanceof MenuElement menuElement)) {
            source.sendMessage(Message.error("easyarmorstands.error.menu-unsupported"));
            return 0;
        }
        menuElement.openMenu(player);
        return Command.SINGLE_SUCCESS;
    }

    private int openEntity(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        Player player = adapter.requireExecutorPlayer(source);
        Entity entity = adapter.getEntity(context, "entity");
        Element element = adapter.require(entityElementResolver).resolve(entity);
        if (element == null) {
            source.sendMessage(Message.error("easyarmorstands.error.unsupported-entity"));
            return 0;
        }
        if (!(element instanceof MenuElement menuElement)) {
            source.sendMessage(Message.error("easyarmorstands.error.menu-unsupported"));
            return 0;
        }
        if (!menuElement.canEdit(player)) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-edit"));
            return 0;
        }
        menuElement.openMenu(player);
        return Command.SINGLE_SUCCESS;
    }
}
