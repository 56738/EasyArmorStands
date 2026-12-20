package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.editor.layer.ValueLayer;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import net.kyori.adventure.text.Component;

import java.util.concurrent.CompletableFuture;

public class SetCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;

    public SetCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("set")
                .requires(adapter.permission(Permissions.EDIT))
                .then(adapter.greedyStringArgument("value")
                        .suggests(adapter.suggestions(this::suggest))
                        .executes(this::run));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.set");
    }

    private int run(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        ValueLayer<?> layer = valueLayer(source);
        return set(source, layer, adapter.getString(context, "value"));
    }

    private <T> int set(CommandSource source, ValueLayer<T> layer, String input) throws CommandSyntaxException {
        StringReader reader = new StringReader(input);
        T value = layer.getArgumentType().parse(reader);
        if (reader.canRead()) {
            throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument().createWithContext(reader);
        }
        try {
            layer.setValue(value);
        } catch (ValueChangeException e) {
            source.sendMessage(Message.error(e.getReason()));
            return 0;
        }
        source.sendMessage(Message.success("easyarmorstands.success.changed-value",
                layer.getName(),
                layer.formatValue(value)));
        return Command.SINGLE_SUCCESS;
    }

    private CompletableFuture<Suggestions> suggest(CommandSource source, CommandContext<?> context, SuggestionsBuilder builder) {
        ValueLayer<?> layer;
        try {
            layer = valueLayer(source);
        } catch (CommandSyntaxException e) {
            return builder.buildFuture();
        }
        return layer.getArgumentType().listSuggestions(context, builder);
    }

    private ValueLayer<?> valueLayer(CommandSource source) throws CommandSyntaxException {
        Layer layer = selectionResolver.session(source).getLayer();
        if (!(layer instanceof ValueLayer<?> valueLayer) || !valueLayer.canSetValue()) {
            throw adapter.createException(Message.component("easyarmorstands.error.set-unsupported"));
        }
        return valueLayer;
    }
}
