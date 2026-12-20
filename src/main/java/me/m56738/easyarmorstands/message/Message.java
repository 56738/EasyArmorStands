package me.m56738.easyarmorstands.message;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEventSource;
import net.kyori.adventure.text.format.TextDecoration;
import org.jspecify.annotations.Nullable;

public class Message {
    static MessageManager messageManager;

    private Message() {
    }

    public static Component format(MessageStyle style, Component component) {
        return messageManager.format(style, component);
    }

    public static Component format(MessageStyle style, String key) {
        return format(style, component(key));
    }

    public static Component format(MessageStyle style, String key, ComponentLike... args) {
        return format(style, component(key, args));
    }

    public static Component title(Component component) {
        return format(MessageStyle.TITLE, component);
    }

    public static Component title(String key) {
        return format(MessageStyle.TITLE, key);
    }

    public static Component title(String key, ComponentLike... args) {
        return format(MessageStyle.TITLE, key, args);
    }

    public static Component success(String key) {
        return format(MessageStyle.SUCCESS, key);
    }

    public static Component success(String key, ComponentLike... args) {
        return format(MessageStyle.SUCCESS, key, args);
    }

    public static Component warning(String key) {
        return format(MessageStyle.WARNING, key);
    }

    public static Component warning(String key, ComponentLike... args) {
        return format(MessageStyle.WARNING, key, args);
    }

    public static Component error(Component component) {
        return format(MessageStyle.ERROR, component);
    }

    public static Component error(String key) {
        return format(MessageStyle.ERROR, key);
    }

    public static Component error(String key, ComponentLike... args) {
        return format(MessageStyle.ERROR, key, args);
    }

    public static Component hint(String key) {
        return format(MessageStyle.HINT, key);
    }

    public static Component hint(String key, ComponentLike... args) {
        return format(MessageStyle.HINT, key, args);
    }

    public static Component chatButton(String key) {
        return format(MessageStyle.CHAT_BUTTON, key);
    }

    public static Component chatButton(String key, ComponentLike... args) {
        return format(MessageStyle.CHAT_BUTTON, key, args);
    }

    public static HoverEventSource<Component> hover(String key) {
        return format(MessageStyle.HOVER, key);
    }

    public static HoverEventSource<Component> hover(String key, ComponentLike... args) {
        return format(MessageStyle.HOVER, key, args);
    }

    public static Component buttonName(Component component) {
        return format(MessageStyle.BUTTON_NAME, component);
    }

    public static Component buttonName(String key) {
        return format(MessageStyle.BUTTON_NAME, key);
    }

    public static Component buttonName(String key, ComponentLike... args) {
        return format(MessageStyle.BUTTON_NAME, key, args);
    }

    public static Component buttonDescription(Component component) {
        return format(MessageStyle.BUTTON_DESCRIPTION, component);
    }

    public static Component buttonDescription(String key) {
        return format(MessageStyle.BUTTON_DESCRIPTION, key);
    }

    public static Component buttonDescription(String key, ComponentLike... args) {
        return format(MessageStyle.BUTTON_DESCRIPTION, key, args);
    }

    public static Component component(String key) {
        return Component.translatable(key);
    }

    public static Component component(String key, ComponentLike... args) {
        return Component.translatable(key, args);
    }

    public static Component command(String command) {
        return Component.text()
                .content(command)
                .decorate(TextDecoration.UNDERLINED)
                .clickEvent(ClickEvent.runCommand(command))
                .hoverEvent(hover("easyarmorstands.click-to-run", Component.text(command)))
                .build();
    }

    public static Component editableValue(Component name, Component value, String command) {
        return Component.text()
                .append(title(name))
                .append(Component.space())
                .append(value)
                .append(Component.space())
                .append(chatButton("easyarmorstands.button.edit")
                        .hoverEvent(hover("easyarmorstands.click-to-edit"))
                        .clickEvent(ClickEvent.suggestCommand(command)))
                .build();
    }

    public static Component editableText(Component name, @Nullable Component text, String command) {
        String serialized = EasyArmorStandsCommon.miniMessage().serializeOr(text, "")
                .replace("\n", "<br>");
        return Component.text()
                .append(title(name))
                .append(Component.space())
                .append(chatButton("easyarmorstands.button.text.edit")
                        .hoverEvent(hover("easyarmorstands.click-to-edit"))
                        .clickEvent(ClickEvent.suggestCommand(command + " " + serialized)))
                .append(Component.space())
                .append(chatButton("easyarmorstands.button.text.copy")
                        .hoverEvent(hover("easyarmorstands.click-to-copy"))
                        .clickEvent(ClickEvent.copyToClipboard(serialized)))
                .append(Component.space())
                .append(chatButton("easyarmorstands.button.text.syntax-help")
                        .hoverEvent(hover("easyarmorstands.click-to-open-minimessage"))
                        .clickEvent(ClickEvent.openUrl("https://docs.papermc.io/adventure/minimessage/format/")))
                .appendNewline()
                .append(text != null ? text : hint("easyarmorstands.hint.not-set"))
                .build();
    }
}
