package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.history.TransactionImpl;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import net.kyori.adventure.text.Component;

public class DestroyCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SessionCommandHelper<S> helper;

    public DestroyCommand(CommandAdapter<S> adapter, SessionCommandHelper<S> helper) {
        this.adapter = adapter;
        this.helper = helper;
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
        ElementSelection selection = helper.selection(source);
        try (TransactionImpl transaction = helper.transaction(source)) {
            for (Element element : selection.elements()) {
                transaction.destroy(element);
            }
            transaction.commit();
        } catch (ChangeException e) {
            source.sendMessage(Message.error(e.getReason()));
            return 0;
        }

        int count = selection.elements().size();
        if (count == 1) {
            source.sendMessage(Message.success("easyarmorstands.success.entity-destroyed"));
        } else {
            source.sendMessage(Message.success("easyarmorstands.success.entity-destroyed.multiple", Component.text(count)));
        }
        return count;
    }
}
