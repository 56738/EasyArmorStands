package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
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
        return LiteralArgumentBuilder.<S>literal("set")
                .requires(adapter.permission(Permissions.EDIT))
                .then(RequiredArgumentBuilder.<S, String>argument("value", StringArgumentType.greedyString())
                        .suggests(this::suggest)
                        .executes(this::run));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.set");
    }

    private int run(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        ValueLayer<?> layer = valueLayer(context);
        return set(source, layer, StringArgumentType.getString(context, "value"));
    }

    private <T> int set(CommandSource source, ValueLayer<T> layer, String input) throws CommandSyntaxException {
        StringReader reader = new StringReader(input);
        T value = layer.getArgumentType().parse(reader);
        if (reader.canRead()) {
            throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument().createWithContext(reader);
        }
        layer.setValue(value);
        source.sendMessage(Message.success("easyarmorstands.success.changed-value",
                layer.getName(),
                layer.formatValue(value)));
        return Command.SINGLE_SUCCESS;
    }

    private CompletableFuture<Suggestions> suggest(CommandContext<S> context, SuggestionsBuilder builder) {
        ValueLayer<?> layer;
        try {
            layer = valueLayer(context);
        } catch (CommandSyntaxException e) {
            return builder.buildFuture();
        }
        return layer.getArgumentType().listSuggestions(context, builder);
    }

    private ValueLayer<?> valueLayer(CommandContext<S> context) throws CommandSyntaxException {
        Layer layer = selectionResolver.session(context).getLayer();
        if (!(layer instanceof ValueLayer<?> valueLayer) || !valueLayer.canSetValue()) {
            throw adapter.createException(Message.component("easyarmorstands.error.set-unsupported"));
        }
        return valueLayer;
    }
}
