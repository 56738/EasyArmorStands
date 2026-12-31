package me.m56738.easyarmorstands.paper.config;

import org.bukkit.configuration.ConfigurationSection;
import org.jspecify.annotations.Nullable;

import java.util.List;

public final class PaperConfigMigrator {
    private static final List<String> LEGACY_V0_KEYS = List.of(
            "editor-scale-min-distance",
            "editor-scale-max-distance",
            "editor-range",
            "editor-selection-range",
            "editor-selection-limit",
            "editor-selection-distance",
            "editor-button-limit",
            "editor-look-threshold",
            "interpolation-ticks",
            "menu-background",
            "message-formats",
            "server-side-translation",
            "swap-hands-button"
    );

    private PaperConfigMigrator() {
    }

    public static void migrate(ConfigurationSection root) {
        if (root.contains("_version.config")) {
            migrateFromVersion(root, root.getInt("_version.config"));
            root.set("_version", null);
            return;
        }
        if (hasLegacyV0Keys(root)) {
            migrateFromVersion(root, -1);
            root.set("_version", null);
            return;
        }
        if (root.contains("_version")) {
            root.set("_version", null);
        }
    }

    private static boolean hasLegacyV0Keys(ConfigurationSection root) {
        if (root.contains("update-check") && !root.isConfigurationSection("update-check")) {
            return true;
        }
        for (String key : LEGACY_V0_KEYS) {
            if (root.contains(key)) {
                return true;
            }
        }
        return false;
    }

    private static void migrateFromVersion(ConfigurationSection root, int version) {
        if (version < 0) {
            migrateInitial(root);
        }
        if (version < 5) {
            move(root, "editor.selection.group", "editor.selection.multiple");
        }
        if (version < 6) {
            move(root, "editor.discovery.limit", "editor.selection.discovery-limit");
            if (root.isConfigurationSection("editor.input-hints")) {
                boolean enabled = root.getBoolean("editor.input-hints.enabled", true);
                root.set("editor.input-hints", enabled);
            }
        }
        if (version < 7) {
            move(root, "editor.allow-non-persistent", "allow-non-persistent");
            move(root, "editor.allow-players", "allow-players");
            move(root, "editor.centered-pivot", "centered-pivot");
            move(root, "editor.flatten-armor-stands", "flatten-armor-stands");
            move(root, "editor.input-hints", "input-hints");
            move(root, "editor.selection", "selection");
            move(root, "editor.tool", "tool");
            migrateLimitScale(root.getConfigurationSection("limits.display-entity"));
        }
    }

    private static void migrateLimitScale(@Nullable ConfigurationSection section) {
        if (section == null || (!section.contains("min-scale") && !section.contains("max-scale"))) {
            return;
        }
        Double min = parseFiniteDouble(section.get("min-scale"));
        Double max = parseFiniteDouble(section.get("max-scale"));
        section.set("min-scale", null);
        section.set("max-scale", null);
        if (min != null || max != null) {
            section.set("enabled", true);
            section.set("min", min != null ? min : Math.min(-16.0, max));
            section.set("max", max != null ? max : Math.max(16.0, min));
        } else {
            section.set("enabled", false);
            section.set("min", -16.0);
            section.set("max", 16.0);
        }
    }

    private static @Nullable Double parseFiniteDouble(@Nullable Object raw) {
        if (raw instanceof Number number) {
            double value = number.doubleValue();
            return Double.isFinite(value) ? value : null;
        }
        if (raw instanceof String s) {
            String trimmed = s.trim();
            if (trimmed.equalsIgnoreCase("Infinity")
                    || trimmed.equalsIgnoreCase("+Infinity")
                    || trimmed.equalsIgnoreCase("-Infinity")
                    || trimmed.equalsIgnoreCase(".inf")
                    || trimmed.equalsIgnoreCase("+.inf")
                    || trimmed.equalsIgnoreCase("-.inf")) {
                return null;
            }
            try {
                double value = Double.parseDouble(trimmed);
                return Double.isFinite(value) ? value : null;
            } catch (NumberFormatException ignored) {
            }
        }
        return null;
    }

    private static void migrateInitial(ConfigurationSection root) {
        if (root.contains("update-check") && !root.isConfigurationSection("update-check")) {
            Object value = root.get("update-check");
            root.set("update-check", null);
            root.set("update-check.enabled", value);
        }
        move(root, "tool", "editor.tool");
        move(root, "editor-selection-range", "editor.selection.range");
        move(root, "editor-selection-limit", "editor.selection.group.limit");
        move(root, "editor-selection-distance", "editor.selection.group.range");
        move(root, "editor-button-limit", "editor.discovery.limit");
        move(root, "message-formats", "message.format");
    }

    private static void move(ConfigurationSection root, String from, String to) {
        if (!root.contains(from)) {
            return;
        }
        List<String> comments = root.getComments(from);
        List<String> inlineComments = root.getInlineComments(from);
        if (root.isConfigurationSection(from)) {
            ConfigurationSection source = root.getConfigurationSection(from);
            if (source != null) {
                ConfigurationSection target = root.createSection(to);
                copySection(source, target);
            }
            root.set(from, null);
        } else {
            Object value = root.get(from);
            root.set(from, null);
            root.set(to, value);
        }
        if (!comments.isEmpty()) {
            root.setComments(to, comments);
        }
        if (!inlineComments.isEmpty()) {
            root.setInlineComments(to, inlineComments);
        }
    }

    private static void copySection(ConfigurationSection source, ConfigurationSection target) {
        for (String key : source.getKeys(false)) {
            List<String> comments = source.getComments(key);
            List<String> inlineComments = source.getInlineComments(key);
            if (source.isConfigurationSection(key)) {
                ConfigurationSection childSource = source.getConfigurationSection(key);
                if (childSource != null) {
                    copySection(childSource, target.createSection(key));
                }
            } else {
                target.set(key, source.get(key));
            }
            if (!comments.isEmpty()) {
                target.setComments(key, comments);
            }
            if (!inlineComments.isEmpty()) {
                target.setInlineComments(key, inlineComments);
            }
        }
    }
}
