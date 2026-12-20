package me.m56738.easyarmorstands.command.global;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.clipboard.Clipboard;
import me.m56738.easyarmorstands.clipboard.ClipboardManager;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.reference.Reference;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public class ClipboardCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final Reference<ClipboardManager> clipboardManager;
    private final Reference<PropertyTypeRegistryImpl> propertyTypeRegistry;

    public ClipboardCommand(CommandAdapter<S> adapter, Reference<ClipboardManager> clipboardManager, Reference<PropertyTypeRegistryImpl> propertyTypeRegistry) {
        this.adapter = adapter;
        this.clipboardManager = clipboardManager;
        this.propertyTypeRegistry = propertyTypeRegistry;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("clipboard")
                .requires(adapter.permission(Permissions.CLIPBOARD))
                .executes(this::show)
                .then(adapter.literal("clear")
                        .executes(this::clear));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.clipboard");
    }

    private int show(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        Clipboard clipboard = getClipboard(source);
        if (clipboard.getProperties().isEmpty()) {
            source.sendMessage(Message.warning("easyarmorstands.warning.clipboard-empty"));
            return 0;
        }
        PropertyTypeRegistryImpl formatter = adapter.require(propertyTypeRegistry);
        source.sendMessage(Message.title("easyarmorstands.title.clipboard"));
        clipboard.getProperties().forEach(property -> source.sendMessage(Component.text()
                .content("* ")
                .color(NamedTextColor.GRAY)
                .append(describeProperty(property, formatter))));
        source.sendMessage(Message.hint("easyarmorstands.hint.paste-clipboard", Message.command("/eas paste")));
        source.sendMessage(Message.hint("easyarmorstands.hint.clear-clipboard", Message.command("/eas clipboard clear")));
        return Command.SINGLE_SUCCESS;
    }

    private int clear(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        Clipboard clipboard = getClipboard(source);
        if (clipboard.getProperties().isEmpty()) {
            source.sendMessage(Message.warning("easyarmorstands.warning.clipboard-empty"));
            return 0;
        }
        clipboard.getProperties().clear();
        source.sendMessage(Message.success("easyarmorstands.success.clipboard-cleared"));
        return Command.SINGLE_SUCCESS;
    }

    private Clipboard getClipboard(CommandSource source) throws CommandSyntaxException {
        PlatformPlayer player = adapter.requireExecutorPlayer(source);
        return adapter.require(clipboardManager).getClipboard(player);
    }

    private <T> Component describeProperty(Property<T> property, PropertyTypeRegistryImpl formatter) {
        PropertyType<T> type = property.getType();
        return Component.text()
                .append(formatter.name(type))
                .append(Component.text(": "))
                .append(formatter.format(type, property.getValue()))
                .build();
    }
}
