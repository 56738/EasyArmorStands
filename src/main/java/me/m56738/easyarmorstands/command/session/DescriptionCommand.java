package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.MannequinPropertyTypes;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.PropertyPermissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.Optional;

public class DescriptionCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SessionCommandHelper<S> helper;

    public DescriptionCommand(CommandAdapter<S> adapter, SessionCommandHelper<S> helper) {
        this.adapter = adapter;
        this.helper = helper;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("description")
                .requires(adapter.permission(PropertyPermissions.MANNEQUIN_DESCRIPTION))
                .executes(this::show)
                .then(adapter.literal("set")
                        .then(adapter.greedyStringArgument("value")
                                .executes(this::set)))
                .then(adapter.literal("clear")
                        .executes(this::clear));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.description");
    }

    private int show(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PropertyContainer properties = helper.properties(source);
        Property<Optional<Component>> property = properties.getOrNull(MannequinPropertyTypes.DESCRIPTION);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.description-unsupported"));
            return 0;
        }
        Component text = property.getValue().orElse(null);
        source.sendMessage(Message.editableText(property.getDefinition().getName(), text, "/eas description set"));
        return Command.SINGLE_SUCCESS;
    }

    private int set(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        Component description = EasyArmorStandsCommon.miniMessage().deserialize(adapter.getString(context, "value"));
        PropertyContainer properties = helper.properties(source);
        Property<Optional<Component>> property = properties.getOrNull(MannequinPropertyTypes.DESCRIPTION);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.description-unsupported"));
            return 0;
        }
        helper.performChange(source, property, Optional.of(description));
        source.sendMessage(Message.success("easyarmorstands.success.changed-description", description.colorIfAbsent(NamedTextColor.WHITE)));
        return Command.SINGLE_SUCCESS;
    }

    private int clear(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PropertyContainer properties = helper.properties(source);
        Property<Optional<Component>> property = properties.getOrNull(MannequinPropertyTypes.DESCRIPTION);
        if (property == null) {
            source.sendMessage(Message.error("easyarmorstands.error.description-unsupported"));
            return 0;
        }
        helper.performChange(source, property, Optional.empty());
        source.sendMessage(Message.success("easyarmorstands.success.removed-description"));
        return Command.SINGLE_SUCCESS;
    }
}
