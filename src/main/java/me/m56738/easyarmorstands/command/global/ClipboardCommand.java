package me.m56738.easyarmorstands.command.global;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeRegistry;
import me.m56738.easyarmorstands.clipboard.Clipboard;
import me.m56738.easyarmorstands.clipboard.ClipboardManager;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.reference.Reference;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.Objects;

import static me.m56738.easyarmorstands.command.DescribedCommand.described;

public class ClipboardCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final Reference<ClipboardManager> clipboardManager;
    private final Reference<PropertyTypeRegistry> propertyTypeRegistry;

    public ClipboardCommand(CommandAdapter<S> adapter, Reference<ClipboardManager> clipboardManager, Reference<PropertyTypeRegistry> propertyTypeRegistry) {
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
                        .executes(described("easyarmorstands.command.description.clipboard.clear", this::clear)));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.clipboard");
    }

    private int show(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PropertyMap properties = getClipboard(source).getProperties();
        if (properties.isEmpty()) {
            source.sendMessage(Message.warning("easyarmorstands.warning.clipboard-empty"));
            return 0;
        }
        PropertyTypeRegistry propertyTypeRegistry = adapter.require(this.propertyTypeRegistry);
        source.sendMessage(Message.title("easyarmorstands.title.clipboard"));
        for (PropertyType<?> type : properties.getTypes()) {
            source.sendMessage(Component.text()
                    .content("* ")
                    .color(NamedTextColor.GRAY)
                    .append(describeProperty(propertyTypeRegistry, properties, type)));
        }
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

    private <T> Component describeProperty(PropertyTypeRegistry propertyTypeRegistry, PropertyMap properties, PropertyType<T> type) {
        PropertyTypeDefinition<T> definition = propertyTypeRegistry.getDefinition(type);
        T value = Objects.requireNonNull(properties.get(type));
        return Component.text()
                .append(definition.getName())
                .append(Component.text(": "))
                .append(definition.getFormatter().format(value))
                .build();
    }
}
