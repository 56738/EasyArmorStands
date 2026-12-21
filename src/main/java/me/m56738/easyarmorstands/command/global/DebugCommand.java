package me.m56738.easyarmorstands.command.global;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.Platform;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.reference.Reference;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import me.m56738.easyarmorstands.session.SessionImpl;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.Objects;

public class DebugCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final Reference<EasyArmorStandsCommon> common;

    public DebugCommand(CommandAdapter<S> adapter, Reference<EasyArmorStandsCommon> common) {
        this.adapter = adapter;
        this.common = common;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("debug")
                .requires(adapter.permission(Permissions.DEBUG))
                .executes(this::run);
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.debug");
    }

    private int run(CommandContext<S> context) throws CommandSyntaxException {
        EasyArmorStandsCommon common = adapter.require(this.common);

        CommandSource source = adapter.getSource(context);

        String version = common.getVersion();
        Platform platform = common.platform();

        source.sendMessage(Component.text("EasyArmorStands v" + version, NamedTextColor.GOLD, TextDecoration.UNDERLINED));
        source.sendMessage(debugLine(Component.text(platform.getName()), Component.text(platform.getVersion())));
        source.sendMessage(debugLine(Component.text("Game"), Component.text(platform.getGameVersion())));

        PlatformPlayer player = source.executorPlayer();
        if (player != null) {
            SessionImpl session = common.getSessionManager().getSession(player);
            Element element = null;
            if (session != null) {
                source.sendMessage(Component.text("Current session:", NamedTextColor.GOLD));
                boolean first = true;
                for (Layer layer : session.getLayerStack()) {
                    source.sendMessage(
                            Component.text("* ", first ? NamedTextColor.GREEN : NamedTextColor.GRAY)
                                    .append(Component.text(layer.getClass().getSimpleName())
                                            .hoverEvent(Component.text(layer.getClass().getName()))));
                    first = false;
                }
                element = session.getElement();
            }
            if (element != null) {
                source.sendMessage(Component.text("Selected element: ", NamedTextColor.GOLD)
                        .append(Component.text(element.getClass().getSimpleName(), NamedTextColor.GREEN)
                                .hoverEvent(Component.text()
                                        .append(Component.text(element.getType().key().asString()))
                                        .appendNewline()
                                        .append(Component.text(element.getClass().getName()))
                                        .build())));
                TextComponent.Builder builder = Component.text();
                builder.color(NamedTextColor.GRAY);
                element.getProperties().forEach(property -> {
                    try {
                        appendPropertyDebug(builder, property, common.getPropertyTypeRegistry());
                    } catch (Exception e) {
                        throw new RuntimeException("Failed to process property: " + property.getType().key(), e);
                    }
                });
                source.sendMessage(builder);
            }
        }
        return Command.SINGLE_SUCCESS;
    }

    private <T> void appendPropertyDebug(TextComponent.Builder builder, Property<T> property, PropertyTypeRegistryImpl propertyTypeRegistry) {
        PropertyType<T> type = property.getType();
        T value = Objects.requireNonNull(property.getValue());

        TextComponent.Builder hover = Component.text();
        hover.append(Component.text(type.key().namespace() + ':', NamedTextColor.YELLOW)
                .append(Component.text(type.key().value(), NamedTextColor.GOLD)));
        hover.appendNewline();
        hover.append(debugLine(Component.text("Type"), Component.text(type.getClass().getName())));
        hover.appendNewline();
        hover.append(debugLine(Component.text("Value"), propertyTypeRegistry.format(type, value)));
        String permission = propertyTypeRegistry.getDefinition(type).getPermission();
        if (permission != null) {
            hover.appendNewline();
            hover.append(debugLine(Component.text("Permission"), Component.text(permission)));
        }

        if (!builder.children().isEmpty()) {
            builder.append(Component.text(", "));
        }
        builder.append(propertyTypeRegistry.name(type).hoverEvent(hover.build()).clickEvent(ClickEvent.copyToClipboard(propertyTypeRegistry.formatAsString(type, value))));
    }

    private Component debugLine(Component key, Component value) {
        return Component.text()
                .append(key.applyFallbackStyle(NamedTextColor.GOLD))
                .append(Component.text(": ", NamedTextColor.GRAY))
                .append(value.applyFallbackStyle(NamedTextColor.GRAY))
                .build();
    }
}
