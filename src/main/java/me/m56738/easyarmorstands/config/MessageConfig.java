package me.m56738.easyarmorstands.config;

import me.m56738.easyarmorstands.message.MessageStyle;

import java.util.EnumMap;
import java.util.Map;

public class MessageConfig {
    public Map<MessageStyle, String> format = defaultFormats();

    public static Map<MessageStyle, String> defaultFormats() {
        Map<MessageStyle, String> map = new EnumMap<>(MessageStyle.class);
        map.put(MessageStyle.BUTTON_DESCRIPTION, "<gray><message>");
        map.put(MessageStyle.BUTTON_NAME, "<blue><message>");
        map.put(MessageStyle.CHAT_BUTTON, "<gray>[<message>]");
        map.put(MessageStyle.ERROR, "<red><message>");
        map.put(MessageStyle.HINT, "<gray><message>");
        map.put(MessageStyle.HOVER, "<gray><message>");
        map.put(MessageStyle.LINK, "<aqua><u><message>");
        map.put(MessageStyle.SUCCESS, "<green><message>");
        map.put(MessageStyle.TITLE, "<gold><message>:");
        map.put(MessageStyle.WARNING, "<yellow><message>");
        return map;
    }
}
