package me.m56738.easyarmorstands.fabric.protocol;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import me.m56738.easyarmorstands.modded.protocol.EditorHudPayload;
import me.m56738.easyarmorstands.protocol.EditorHudCodec;
import me.m56738.easyarmorstands.protocol.EditorHudState;
import me.m56738.easyarmorstands.protocol.InputHint;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EditorHudPayloadTest {
    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void decodesBytesEncodedByCoreCodec() {
        EditorHudState state = new EditorHudState(
                net.kyori.adventure.text.Component.text("Select an entity"),
                net.kyori.adventure.text.Component.text("Head", NamedTextColor.GOLD),
                List.of(
                        new InputHint(
                                net.kyori.adventure.text.Component.keybind("key.swapOffhand"),
                                net.kyori.adventure.text.Component.text("Menu", NamedTextColor.YELLOW)),
                        new InputHint(
                                net.kyori.adventure.text.Component.translatable("key.sneak"),
                                net.kyori.adventure.text.Component.text("Menü / Выбрать", NamedTextColor.GRAY))
                ));
        byte[] bytes = EditorHudCodec.encode(state, Locale.US);

        ByteBuf buf = Unpooled.wrappedBuffer(bytes);
        EditorHudPayload decoded = EditorHudPayload.STREAM_CODEC.decode(buf);

        assertEquals(0, buf.readableBytes());
        assertEquals(Component.literal("Select an entity"), decoded.status());
        assertEquals(Component.literal("Head").withStyle(ChatFormatting.GOLD), decoded.cursor());
        assertEquals(2, decoded.hints().size());
        assertEquals(Component.keybind("key.swapOffhand"), decoded.hints().get(0).key());
        assertEquals(Component.literal("Menu").withStyle(ChatFormatting.YELLOW), decoded.hints().get(0).label());
        assertEquals(Component.translatable("key.sneak"), decoded.hints().get(1).key());
        assertEquals(Component.literal("Menü / Выбрать").withStyle(ChatFormatting.GRAY), decoded.hints().get(1).label());
    }

    @Test
    void roundTripsViaStreamCodec() {
        EditorHudPayload payload = new EditorHudPayload(
                Component.literal("Select an entity"),
                Component.literal("Right Arm"),
                List.of(new EditorHudPayload.Entry(
                        Component.keybind("key.use"),
                        Component.literal("Select").withStyle(ChatFormatting.GREEN))));

        ByteBuf buf = Unpooled.buffer();
        EditorHudPayload.STREAM_CODEC.encode(buf, payload);
        EditorHudPayload decoded = EditorHudPayload.STREAM_CODEC.decode(buf);

        assertEquals(0, buf.readableBytes());
        assertEquals(payload, decoded);
    }

    @Test
    void payloadIdMatchesChannel() {
        assertEquals("easyarmorstands:hud/v1", EditorHudPayload.ID.toString());
    }
}
