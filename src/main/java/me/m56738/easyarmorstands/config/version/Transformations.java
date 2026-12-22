package me.m56738.easyarmorstands.config.version;

import me.m56738.easyarmorstands.config.MessageConfig;
import me.m56738.easyarmorstands.config.version.game.ReplaceTransformAction;
import me.m56738.easyarmorstands.lib.configurate.transformation.ConfigurationTransformation;
import me.m56738.easyarmorstands.lib.configurate.transformation.TransformAction;

import static me.m56738.easyarmorstands.lib.configurate.NodePath.path;

public class Transformations {
    public static ConfigurationTransformation.Versioned config() {
        return ConfigurationTransformation.versionedBuilder()
                .versionKey("_version", "config")
                .addVersion(0, initialTransform())
                .addVersion(1, ConfigurationTransformation.builder()
                        .addAction(path("integration", "Towny", "allow-wilderness"), TransformAction.remove())
                        .build())
                .addVersion(2, ConfigurationTransformation.builder()
                        .addAction(path("editor", "tool", "description"), TransformAction.remove())
                        .build())
                .addVersion(3, ConfigurationTransformation.builder()
                        .addAction(path("editor", "input-hints"), (p, v) -> new Object[]{"editor", "input-hints", "enabled"})
                        .build())
                .addVersion(4, ConfigurationTransformation.builder()
                        .addAction(path("message", "server-side-translation"), TransformAction.remove())
                        .addAction(path("editor", "menu"), TransformAction.remove())
                        .build())
                .addVersion(5, ConfigurationTransformation.builder()
                        .addAction(path("editor", "selection", "group"), (p, v) -> new Object[]{"editor", "selection", "multiple"})
                        .build())
                .build();
    }

    public static ConfigurationTransformation.Versioned properties() {
        return ConfigurationTransformation.versionedBuilder()
                .versionKey("_version", "config")
                .addVersion(0, ConfigurationTransformation.builder()
                        .addAction(path("easyarmorstands:armor_stand/base_plate", "button", "data"),
                                ReplaceTransformAction.replace(int.class, -1, null))
                        .addAction(path("easyarmorstands:armor_stand/lock", "button", "data"),
                                ReplaceTransformAction.replace(int.class, -1, null))
                        .addAction(path("easyarmorstands:armor_stand/marker", "button", "data"),
                                ReplaceTransformAction.replace(int.class, -1, null))
                        .addAction(path("easyarmorstands:armor_stand/size", "button", "data"),
                                ReplaceTransformAction.replace(int.class, -1, null))
                        .build())
                .build();
    }

    public static ConfigurationTransformation initialTransform() {
        return ConfigurationTransformation.builder()
                .addAction(path("update-check"),
                        (path, value) -> new Object[]{"update-check", "enabled"})
                .addAction(path("tool"),
                        (path, value) -> new Object[]{"editor", "tool"})
                .addAction(path("editor-scale-min-distance"),
                        (path, value) -> new Object[]{"editor", "scale", "min-distance"})
                .addAction(path("editor-scale-max-distance"),
                        (path, value) -> new Object[]{"editor", "scale", "max-distance"})
                .addAction(path("editor-range"),
                        (path, value) -> new Object[]{"editor", "button", "range"})
                .addAction(path("editor-selection-range"),
                        (path, value) -> new Object[]{"editor", "selection", "range"})
                .addAction(path("editor-selection-limit"),
                        (path, value) -> new Object[]{"editor", "selection", "group", "limit"})
                .addAction(path("editor-selection-distance"),
                        (path, value) -> new Object[]{"editor", "selection", "group", "range"})
                .addAction(path("editor-button-limit"),
                        (path, value) -> new Object[]{"editor", "discovery", "limit"})
                .addAction(path("editor-look-threshold"),
                        (path, value) -> new Object[]{"editor", "button", "threshold"})
                .addAction(path("interpolation-ticks"),
                        (path, value) -> new Object[]{"editor", "button", "interpolation-ticks"})
                .addAction(path("menu-background"),
                        (path, value) -> new Object[]{"editor", "menu", "background"})
                .addAction(path("message-formats"),
                        (path, value) -> {
                            value.set(MessageConfig.formatType(), value.get(MessageConfig.formatType()));
                            return new Object[]{"message", "format"};
                        })
                .addAction(path("server-side-translation"),
                        (path, value) -> new Object[]{"message", "server-side-translation"})
                .addAction(path("swap-hands-button"), TransformAction.remove())
                .build();
    }
}
