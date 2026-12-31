package me.m56738.easyarmorstands.generator;

import me.m56738.easyarmorstands.config.EasConfig;
import me.m56738.easyarmorstands.config.schema.ConfigNode;
import me.m56738.easyarmorstands.config.schema.ConfigSection;
import me.m56738.easyarmorstands.config.schema.EasConfigSchema;
import net.kyori.adventure.key.Key;

import java.util.HashSet;
import java.util.Set;

final class ConfigDocs {
    private static final String PREFIX = "easyarmorstands.configuration.";
    private static final String TRUE_FALSE = "`true` or `false`";

    private final Messages messages;
    private final Set<String> paths = new HashSet<>();
    private final MarkdownTable optionTable = new MarkdownTable("Option", "Description", "Value", "Default");
    private final MarkdownTable messageTable = new MarkdownTable("Option", "Default");

    ConfigDocs(Messages messages) {
        this.messages = messages;
        addSection("", EasConfigSchema.ROOT, new EasConfig(), true);
    }

    Set<String> paths() {
        return paths;
    }

    MarkdownTable generateOptions() {
        return optionTable;
    }

    MarkdownTable generateMessages() {
        return messageTable;
    }

    private <T> void addSection(String prefix, ConfigSection<T> section, T defaults, boolean guiVisible) {
        for (ConfigNode<T> node : section.children()) {
            String path = prefix + node.key();
            switch (node) {
                case ConfigNode.BooleanValue<T> opt ->
                        addOption(path, node, guiVisible, TRUE_FALSE, String.valueOf(opt.getter().test(defaults)));
                case ConfigNode.IntValue<T> opt ->
                        addOption(path, node, guiVisible, "Integer" + formatRange(opt.min(), opt.max(), Integer.MIN_VALUE, Integer.MAX_VALUE), String.valueOf(opt.getter().applyAsInt(defaults)));
                case ConfigNode.DoubleValue<T> opt ->
                        addOption(path, node, guiVisible, "Number" + formatRange(opt.min(), opt.max(), -Double.MAX_VALUE, Double.MAX_VALUE), String.valueOf(opt.getter().applyAsDouble(defaults)));
                case ConfigNode.StringValue<T> opt ->
                        addOption(path, node, guiVisible, "Text", opt.getter().apply(defaults));
                case ConfigNode.ItemKey<T> opt ->
                        addOption(path, node, guiVisible, "Item ID", opt.getter().apply(defaults).asMinimalString());
                case ConfigNode.OptionalKey<T> opt -> {
                    Key value = opt.getter().apply(defaults);
                    addOption(path, node, guiVisible, "ID or empty", value != null ? value.asMinimalString() : "");
                }
                case ConfigNode.Section<T, ?> opt -> addSubsection(path, opt, defaults, guiVisible);
            }
        }
    }

    private <T, S> void addSubsection(String path, ConfigNode.Section<T, S> node, T defaults, boolean guiVisible) {
        addSection(path + ".", node.section(), node.getter().apply(defaults), guiVisible && node.guiVisible());
    }

    private void addOption(String path, ConfigNode<?> node, boolean guiVisible, String value, String defaultValue) {
        paths.add(path);
        if (path.startsWith("message.format.")) {
            messageTable.row(MarkdownTable.code(path), MarkdownTable.codeOrEmpty(defaultValue));
            return;
        }
        if (!guiVisible) {
            throw new GeneratorException("Hidden option is not documented: " + path);
        }
        String description = messages.get(PREFIX + node.resolveTranslationKey(path) + ".tooltip");
        optionTable.row(MarkdownTable.code(path), description, value, MarkdownTable.codeOrEmpty(defaultValue));
    }

    private static String formatRange(Number min, Number max, Number lowest, Number highest) {
        boolean hasMin = !min.equals(lowest);
        boolean hasMax = !max.equals(highest);
        if (hasMin && hasMax) {
            return " from " + min + " to " + max;
        } else if (hasMin) {
            return ", at least " + min;
        } else if (hasMax) {
            return ", at most " + max;
        }
        return "";
    }
}
