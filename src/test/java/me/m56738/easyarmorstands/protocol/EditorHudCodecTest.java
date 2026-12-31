package me.m56738.easyarmorstands.protocol;

import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class EditorHudCodecTest {
    @Test
    void encodesEmptyHud() {
        byte[] encoded = EditorHudCodec.encode(EditorHudState.EMPTY, Locale.US);
        assertArrayEquals(new byte[]{2, '"', '"', 2, '"', '"', 0}, encoded);
    }

    @Test
    void encodesUtf8ByteLength() {
        EditorHudState hud = new EditorHudState(Component.text("ü"), Component.empty(), List.of());
        byte[] encoded = EditorHudCodec.encode(hud, Locale.US);
        byte[] statusJson = "\"ü\"".getBytes(StandardCharsets.UTF_8);
        assertEquals(statusJson.length, encoded[0]);
    }

    @Test
    void channelKeyIsVersioned() {
        assertEquals("easyarmorstands:hud/v1", EditorHudSender.CHANNEL.asString());
    }
}
