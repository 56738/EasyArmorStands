package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementDestroyException;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.ElementSelection;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.history.HistoryManager;
import me.m56738.easyarmorstands.history.action.ActionFactory;
import me.m56738.easyarmorstands.history.action.ElementDestroyAction;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.reference.Reference;
import net.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.List;

public class DestroyCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;
    private final Reference<ElementAccessChecker> accessChecker;
    private final Reference<HistoryManager> historyManager;
    private final Reference<ActionFactory> actionFactory;

    public DestroyCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver, Reference<ElementAccessChecker> accessChecker, Reference<HistoryManager> historyManager, Reference<ActionFactory> actionFactory) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
        this.accessChecker = accessChecker;
        this.historyManager = historyManager;
        this.actionFactory = actionFactory;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("destroy")
                .requires(adapter.permission(Permissions.DESTROY))
                .executes(this::run);
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.destroy");
    }

    private int run(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PlatformPlayer player = adapter.requireExecutorPlayer(source);
        ElementSelection selection = selectionResolver.selection(source);
        ElementAccessChecker accessChecker = adapter.require(this.accessChecker);
        ActionFactory actionFactory = adapter.require(this.actionFactory);

        List<ElementDestroyAction> actions = new ArrayList<>();
        Component error = null;
        for (Element element : selection.elements()) {
            ElementDestroyAction action = actionFactory.destroy(element);
            try {
                accessChecker.checkDestroy(player, element);
                element.destroy();
            } catch (ElementDestroyException e) {
                error = e.getReason();
                continue;
            }
            actions.add(action);
        }

        int count = actions.size();
        adapter.require(historyManager).getHistory(player).push(actions, Message.component("easyarmorstands.history.destroy-elements", Component.text(count)));

        if (count > 1) {
            source.sendMessage(Message.success("easyarmorstands.success.entity-destroyed.multiple", Component.text(count)));
        } else if (count == 1) {
            source.sendMessage(Message.success("easyarmorstands.success.entity-destroyed"));
        } else if (error != null) {
            source.sendMessage(Message.error(error));
        } else {
            source.sendMessage(Message.error("easyarmorstands.error.destroy-unsupported"));
        }
        return count;
    }
}
