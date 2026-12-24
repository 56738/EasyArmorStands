package me.m56738.easyarmorstands.command.global;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.history.History;
import me.m56738.easyarmorstands.history.HistoryEntry;
import me.m56738.easyarmorstands.history.HistoryManager;
import me.m56738.easyarmorstands.history.TransactionFactoryImpl;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.reference.Reference;
import net.kyori.adventure.text.Component;

public class RedoCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final Reference<HistoryManager> historyManager;
    private final Reference<TransactionFactoryImpl> transactionFactory;

    public RedoCommand(CommandAdapter<S> adapter, Reference<HistoryManager> historyManager, Reference<TransactionFactoryImpl> transactionFactory) {
        this.adapter = adapter;
        this.historyManager = historyManager;
        this.transactionFactory = transactionFactory;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("redo")
                .requires(adapter.permission(Permissions.REDO))
                .executes(context -> run(context, 1))
                .then(adapter.integerArgument("count", 1, 10)
                        .executes(context -> run(context, adapter.getInteger(context, "count"))));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.redo");
    }

    private int run(CommandContext<S> context, int count) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PlatformPlayer player = adapter.requireExecutorPlayer(source);
        History history = adapter.require(historyManager).getHistory(player);
        TransactionFactoryImpl transactionFactory = adapter.require(this.transactionFactory);
        int done = 0;
        for (int i = 0; i < count; i++) {
            HistoryEntry entry = history.takeRedoEntry();
            if (entry != null) {
                try {
                    entry.execute(transactionFactory, player);
                } catch (ChangeException e) {
                    source.sendMessage(Message.error("easyarmorstands.error.cannot-redo", entry.description()));
                    source.sendMessage(Message.error(e.getReason()));
                    break;
                }
                source.sendMessage(Message.success("easyarmorstands.success.redone-change", entry.description()));
                done++;
            } else {
                source.sendMessage(Message.error("easyarmorstands.error.nothing-to-redo"));
                break;
            }
        }
        return done;
    }
}
