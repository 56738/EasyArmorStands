package me.m56738.easyarmorstands.command.global;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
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
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.Iterator;

public class HistoryCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final Reference<HistoryManager> historyManager;

    public HistoryCommand(CommandAdapter<S> adapter, Reference<HistoryManager> historyManager) {
        this.adapter = adapter;
        this.historyManager = historyManager;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("history")
                .requires(adapter.permission(Permissions.HISTORY))
                .executes(this::run);
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.history");
    }

    private int run(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        Player player = adapter.requireExecutorPlayer(source);
        History history = adapter.require(historyManager).getHistory(player);
        if (history.getPast().isEmpty()) {
            source.sendMessage(Message.warning("easyarmorstands.warning.history-empty"));
            return 0;
        }
        source.sendMessage(Message.title("easyarmorstands.title.history"));
        for (Iterator<Action> it = history.getPast().descendingIterator(); it.hasNext(); ) {
            Action action = it.next();
            source.sendMessage(Component.text()
                    .content("* ")
                    .color(NamedTextColor.GRAY)
                    .append(action.describe()));
        }
        return history.getPast().size();
    }
}
