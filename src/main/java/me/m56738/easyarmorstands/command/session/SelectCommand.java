package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import net.kyori.adventure.text.Component;

public class SelectCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final EntitySelectionHandler<S> selectionHandler;

    public SelectCommand(CommandAdapter<S> adapter, EntitySelectionHandler<S> selectionHandler) {
        this.adapter = adapter;
        this.selectionHandler = selectionHandler;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("select")
                .requires(adapter.permission(Permissions.SELECT))
                .then(adapter.entitiesArgument("entities")
                        .executes(this::run));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.select");
    }

    private int run(CommandContext<S> context) throws CommandSyntaxException {
        return selectionHandler.select(context, adapter.getEntities(context, "entities"));
    }
}
