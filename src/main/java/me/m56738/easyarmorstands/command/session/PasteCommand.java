package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.api.transaction.Transaction;
import me.m56738.easyarmorstands.clipboard.Clipboard;
import me.m56738.easyarmorstands.clipboard.ClipboardManager;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.reference.Reference;
import me.m56738.easyarmorstands.util.PropertyCopier;
import net.kyori.adventure.text.Component;

public class PasteCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SessionCommandHelper<S> helper;
    private final Reference<ClipboardManager> clipboardManager;

    public PasteCommand(CommandAdapter<S> adapter, SessionCommandHelper<S> helper, Reference<ClipboardManager> clipboardManager) {
        this.adapter = adapter;
        this.helper = helper;
        this.clipboardManager = clipboardManager;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("paste")
                .requires(adapter.permission(Permissions.CLIPBOARD))
                .executes(this::run);
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.paste");
    }

    private int run(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PlatformPlayer player = adapter.requireExecutorPlayer(source);
        ElementSelection selection = helper.selection(source);
        Clipboard clipboard = adapter.require(clipboardManager).getClipboard(player);
        if (clipboard.getProperties().isEmpty()) {
            source.sendMessage(Message.error("easyarmorstands.error.clipboard-empty"));
            source.sendMessage(Message.hint("easyarmorstands.hint.copy-property"));
            source.sendMessage(Message.hint("easyarmorstands.hint.copy-all-properties", Message.command("/eas copy")));
            return 0;
        }

        PropertyCopier copier = new PropertyCopier();
        try (Transaction transaction = helper.transaction(source)) {
            PropertyContainer properties = helper.properties(selection);
            copier.copyProperties(transaction, properties, clipboard.getProperties());
            transaction.commit();
        } catch (ChangeException e) {
            source.sendMessage(Message.error(e.getReason()));
            return 0;
        }

        if (copier.getSuccessCount() > 0) {
            source.sendMessage(Message.success("easyarmorstands.success.clipboard-pasted"));
            if (copier.getUnsupportedCount() > 0) {
                source.sendMessage(Message.warning("easyarmorstands.warning.clipboard-partial"));
            }
        } else if (copier.getUnsupportedCount() > 0) {
            source.sendMessage(Message.error("easyarmorstands.error.clipboard-failed"));
        }
        return copier.getSuccessCount();
    }
}
