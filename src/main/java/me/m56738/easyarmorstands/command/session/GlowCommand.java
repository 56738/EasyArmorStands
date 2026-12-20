package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.PropertyFormatter;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.api.color.RGBColor;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.reference.Reference;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;

import java.util.Optional;

public class GlowCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;
    private final Reference<PropertyFormatter> propertyFormatter;

    public GlowCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver, Reference<PropertyFormatter> propertyFormatter) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
        this.propertyFormatter = propertyFormatter;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("glow")
                .requires(selectionResolver.propertyPermission(DisplayPropertyTypes.GLOW_COLOR))
                .then(adapter.literal("color")
                        .then(adapter.namedColorArgument("name")
                                .executes(context -> setColor(context, adapter.getNamedColor(context, "name"))))
                        .then(adapter.hexColorArgument("hex")
                                .executes(context -> setColor(context, adapter.getHexColor(context, "hex")))))
                .then(adapter.literal("reset")
                        .executes(this::reset));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.glow.color");
    }

    private int setColor(CommandContext<S> context, TextColor color) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
        Property<Optional<RGBColor>> property = properties.getOrNull(DisplayPropertyTypes.GLOW_COLOR);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.glow-color-unsupported"));
            return 0;
        }
        Optional<RGBColor> value = Optional.of(RGBColor.of(color.value()));
        if (!property.setValue(value)) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-change"));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-glow-color",
                adapter.require(propertyFormatter).format(property.getType(), value)));
        return Command.SINGLE_SUCCESS;
    }

    private int reset(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PropertyContainer properties = selectionResolver.properties(source, selectionResolver.selection(source));
        Property<Optional<RGBColor>> property = properties.getOrNull(DisplayPropertyTypes.GLOW_COLOR);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.glow-color-unsupported"));
            return 0;
        }
        Optional<RGBColor> value = Optional.empty();
        if (!property.setValue(value)) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-change"));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.changed-glow-color",
                adapter.require(propertyFormatter).format(property.getType(), value)));
        return Command.SINGLE_SUCCESS;
    }
}
