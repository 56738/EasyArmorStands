package me.m56738.easyarmorstands.modded.protocol;

import com.mojang.serialization.JsonOps;
import io.netty.buffer.ByteBuf;
import me.m56738.easyarmorstands.platform.modded.ModdedPlatform;
import me.m56738.easyarmorstands.protocol.EditorHudCodec;
import me.m56738.easyarmorstands.protocol.EditorHudSender;
import me.m56738.easyarmorstands.protocol.EditorHudState;
import me.m56738.easyarmorstands.protocol.InputHint;
import net.kyori.adventure.platform.modcommon.MinecraftAudiences;
import net.kyori.adventure.translation.GlobalTranslator;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public record EditorHudPayload(Component status, Component cursor, List<Entry> hints) implements CustomPacketPayload {
    public static final EditorHudPayload EMPTY = new EditorHudPayload(Component.empty(), Component.empty(), List.of());
    public static final Identifier ID = MinecraftAudiences.asNative(EditorHudSender.CHANNEL);
    public static final Type<EditorHudPayload> TYPE = new Type<>(ID);

    private static final StreamCodec<ByteBuf, Component> COMPONENT_CODEC =
            ByteBufCodecs.lenientJson(EditorHudCodec.MAX_JSON_LENGTH)
                    .apply(ByteBufCodecs.fromCodec(JsonOps.INSTANCE, ComponentSerialization.CODEC));

    public static final StreamCodec<ByteBuf, EditorHudPayload> STREAM_CODEC = StreamCodec.composite(
            COMPONENT_CODEC, EditorHudPayload::status,
            COMPONENT_CODEC, EditorHudPayload::cursor,
            Entry.STREAM_CODEC.apply(ByteBufCodecs.list(EditorHudCodec.MAX_HINTS)), EditorHudPayload::hints,
            EditorHudPayload::new);

    public EditorHudPayload {
        hints = List.copyOf(hints);
    }

    public record Entry(Component key, Component label) {
        public static final StreamCodec<ByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                COMPONENT_CODEC, Entry::key,
                COMPONENT_CODEC, Entry::label,
                Entry::new);
    }

    public static EditorHudPayload fromState(ModdedPlatform platform, Locale locale, EditorHudState state) {
        if (state.isEmpty()) {
            return EMPTY;
        }
        Component status = toNative(platform, locale, state.status());
        Component cursor = toNative(platform, locale, state.cursor());
        List<Entry> entries = new ArrayList<>(state.hints().size());
        for (InputHint hint : state.hints()) {
            entries.add(new Entry(
                    toNative(platform, locale, hint.key()),
                    toNative(platform, locale, hint.label())));
        }
        return new EditorHudPayload(status, cursor, entries);
    }

    private static Component toNative(ModdedPlatform platform, Locale locale, net.kyori.adventure.text.Component component) {
        if (component.equals(net.kyori.adventure.text.Component.empty())) {
            return Component.empty();
        }
        return platform.toNative(GlobalTranslator.render(component, locale));
    }

    @Override
    public Type<EditorHudPayload> type() {
        return TYPE;
    }
}
