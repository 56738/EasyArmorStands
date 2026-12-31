package me.m56738.easyarmorstands.generator;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.TranslatableComponent;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * The English messages.
 */
final class Messages {
    private static final String PATH = "/assets/easyarmorstands/lang/en_us.json";

    private final Map<String, String> messages = new HashMap<>();

    Messages() throws IOException {
        try (InputStream stream = Objects.requireNonNull(Messages.class.getResourceAsStream(PATH), PATH)) {
            JsonElement json = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
            for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject().entrySet()) {
                messages.put(entry.getKey(), entry.getValue().getAsString());
            }
        }
    }

    String get(String key) {
        String message = messages.get(key);
        if (message == null) {
            throw new GeneratorException("Missing message: " + key);
        }
        return message;
    }

    String get(ComponentLike component) {
        TranslatableComponent translatable = (TranslatableComponent) component.asComponent();
        return String.format(get(translatable.key()), translatable.arguments().stream().map(this::get).toArray());
    }
}
