package me.m56738.easyarmorstands.protocol;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.translation.GlobalTranslator;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public final class EditorHudCodec {
    public static final int MAX_HINTS = 64;
    public static final int MAX_JSON_LENGTH = 32767;
    private static final String EMPTY_COMPONENT_JSON = "\"\"";

    private EditorHudCodec() {
    }

    public static byte[] encode(EditorHudState state, Locale locale) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writeComponent(out, state.status(), locale);
        writeComponent(out, state.cursor(), locale);
        int count = Math.min(state.hints().size(), MAX_HINTS);
        writeVarInt(out, count);
        for (int i = 0; i < count; i++) {
            InputHint hint = state.hints().get(i);
            writeComponent(out, hint.key(), locale);
            writeComponent(out, hint.label(), locale);
        }
        return out.toByteArray();
    }

    private static void writeComponent(ByteArrayOutputStream out, Component component, Locale locale) {
        String json = GsonComponentSerializer.gson().serialize(GlobalTranslator.render(component, locale));
        if (json.length() > MAX_JSON_LENGTH) {
            json = EMPTY_COMPONENT_JSON;
        }
        writeUtf(out, json);
    }

    private static void writeVarInt(ByteArrayOutputStream out, int value) {
        int v = value;
        while ((v & ~0x7F) != 0) {
            out.write((v & 0x7F) | 0x80);
            v >>>= 7;
        }
        out.write(v);
    }

    private static void writeUtf(ByteArrayOutputStream out, String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        writeVarInt(out, bytes.length);
        out.write(bytes, 0, bytes.length);
    }
}
