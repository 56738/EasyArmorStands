package me.m56738.easyarmorstands.command.global;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.history.History;
import me.m56738.easyarmorstands.history.HistoryManager;
import me.m56738.easyarmorstands.history.action.Action;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.Player;
import me.m56738.easyarmorstands.platform.reference.Reference;
import net.kyori.adventure.text.Component;

public class RedoCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final Reference<HistoryManager> historyManager;

    public RedoCommand(CommandAdapter<S> adapter, Reference<HistoryManager> historyManager) {
        this.adapter = adapter;
        this.historyManager = historyManager;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("redo")
                .requires(adapter.permission(Permissions.REDO))
                .executes(context -> run(context, 1))
                .then(RequiredArgumentBuilder.<S, Integer>argument("count", IntegerArgumentType.integer(1, 10))
                        .executes(context -> run(context, IntegerArgumentType.getInteger(context, "count"))));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.redo");
    }

    private int run(CommandContext<S> context, int count) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        Player player = adapter.requireExecutorPlayer(source);
        History history = adapter.require(historyManager).getHistory(player);
        int done = 0;
        for (int i = 0; i < count; i++) {
            Action action = history.takeRedoAction();
            if (action != null) {
                if (!action.execute(player)) {
                    source.sendMessage(Message.error("easyarmorstands.error.cannot-redo", action.describe()));
                    break;
                }
                source.sendMessage(Message.success("easyarmorstands.success.redone-change", action.describe()));
                done++;
            } else {
                source.sendMessage(Message.error("easyarmorstands.error.nothing-to-redo"));
                break;
            }
        }
        return done;
    }
}
