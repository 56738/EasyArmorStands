package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.clipboard.Clipboard;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.ElementSelection;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.Player;
import me.m56738.easyarmorstands.platform.reference.Reference;
import me.m56738.easyarmorstands.util.PropertyCopier;
import net.kyori.adventure.text.Component;

public class PasteCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;
    private final Reference<EasyArmorStandsCommon> common;

    public PasteCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver, Reference<EasyArmorStandsCommon> common) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
        this.common = common;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("paste")
                .requires(adapter.permission(Permissions.CLIPBOARD))
                .executes(this::run);
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.paste");
    }

    private int run(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        Player player = adapter.requireExecutorPlayer(source);
        EasyArmorStandsCommon common = adapter.require(this.common);
        ElementSelection selection = selectionResolver.selection(context);
        Clipboard clipboard = common.getClipboard(player);
        if (clipboard.getProperties().isEmpty()) {
            source.sendMessage(Message.error("easyarmorstands.error.clipboard-empty"));
            source.sendMessage(Message.hint("easyarmorstands.hint.copy-property"));
            source.sendMessage(Message.hint("easyarmorstands.hint.copy-all-properties", Message.command("/eas copy")));
            return 0;
        }

        PropertyCopier copier = new PropertyCopier();
        PropertyContainer properties = selectionResolver.properties(context, selection);
        copier.copyProperties(properties, clipboard.getProperties());
        properties.commit(Message.component("easyarmorstands.history.clipboard-pasted"));

        if (copier.getSuccessCount() > 0) {
            source.sendMessage(Message.success("easyarmorstands.success.clipboard-pasted"));
            if (copier.getFailureCount() > 0) {
                source.sendMessage(Message.warning("easyarmorstands.warning.clipboard-partial"));
            }
        } else if (copier.getFailureCount() > 0) {
            source.sendMessage(Message.error("easyarmorstands.error.clipboard-failed"));
        }
        return copier.getSuccessCount();
    }
}
