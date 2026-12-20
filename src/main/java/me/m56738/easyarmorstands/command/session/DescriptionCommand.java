package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.MannequinPropertyTypes;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.Optional;

public class DescriptionCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;

    public DescriptionCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("description")
                .requires(selectionResolver.propertyPermission(MannequinPropertyTypes.DESCRIPTION))
                .executes(this::show)
                .then(LiteralArgumentBuilder.<S>literal("set")
                        .then(RequiredArgumentBuilder.<S, String>argument("value", StringArgumentType.greedyString())
                                .executes(this::set)))
                .then(LiteralArgumentBuilder.<S>literal("clear")
                        .executes(this::clear));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.description");
    }

    private int show(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        PropertyContainer properties = selectionResolver.properties(context, selectionResolver.selection(context));
        Property<Optional<Component>> property = properties.getOrNull(MannequinPropertyTypes.DESCRIPTION);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.description-unsupported"));
            return 0;
        }
        Component text = property.getValue().orElse(null);
        source.sendMessage(Message.editableText(MannequinPropertyTypes.DESCRIPTION.getName(), text, "/eas description set"));
        return Command.SINGLE_SUCCESS;
    }

    private int set(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        Component description = EasyArmorStandsCommon.miniMessage().deserialize(StringArgumentType.getString(context, "value"));
        PropertyContainer properties = selectionResolver.properties(context, selectionResolver.selection(context));
        Property<Optional<Component>> property = properties.getOrNull(MannequinPropertyTypes.DESCRIPTION);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.description-unsupported"));
            return 0;
        }
        property.setValue(Optional.of(description));
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-description", description.colorIfAbsent(NamedTextColor.WHITE)));
        return Command.SINGLE_SUCCESS;
    }

    private int clear(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        PropertyContainer properties = selectionResolver.properties(context, selectionResolver.selection(context));
        Property<Optional<Component>> property = properties.getOrNull(MannequinPropertyTypes.DESCRIPTION);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.description-unsupported"));
            return 0;
        }
        property.setValue(Optional.empty());
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.removed-description"));
        return Command.SINGLE_SUCCESS;
    }
}
