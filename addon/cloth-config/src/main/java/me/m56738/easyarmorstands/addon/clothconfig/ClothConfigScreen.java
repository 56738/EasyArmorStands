package me.m56738.easyarmorstands.addon.clothconfig;

import me.m56738.easyarmorstands.config.EasConfig;
import me.m56738.easyarmorstands.config.EasConfigStore;
import me.m56738.easyarmorstands.config.schema.ConfigNode;
import me.m56738.easyarmorstands.config.schema.ConfigSection;
import me.m56738.easyarmorstands.config.schema.EasConfigSchema;
import me.m56738.easyarmorstands.registry.ItemTypeKeys;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.impl.builders.AbstractFieldBuilder;
import me.shedaniel.clothconfig2.impl.builders.DoubleFieldBuilder;
import me.shedaniel.clothconfig2.impl.builders.IntFieldBuilder;
import me.shedaniel.clothconfig2.impl.builders.SubCategoryBuilder;
import net.kyori.adventure.key.InvalidKeyException;
import net.kyori.adventure.key.Key;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

final class ClothConfigScreen {
    private static final String PREFIX = "easyarmorstands.configuration.";

    private ClothConfigScreen() {
    }

    static Screen create(@Nullable Screen parent) {
        EasConfigStore store = Objects.requireNonNull(EasConfigStore.Holder.get());
        EasConfig config = store.load();
        EasConfig defaults = new EasConfig();

        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable(PREFIX + "title"))
                .setSavingRunnable(() -> store.save(config));

        ConfigEntryBuilder entries = builder.entryBuilder();

        ConfigCategory category = builder.getOrCreateCategory(Component.translatable(PREFIX + "title"));
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getSingleplayerServer() == null && minecraft.getCurrentServer() != null) {
            category.addEntry(entries.startTextDescription(
                    Component.translatable(PREFIX + "remote-server-notice").withStyle(ChatFormatting.YELLOW)).build());
        }

        addSectionEntries(entries, "", EasConfigSchema.ROOT, config, defaults, category::addEntry);

        return builder.build();
    }

    private static <T> void addSectionEntries(
            ConfigEntryBuilder entries,
            String prefix,
            ConfigSection<T> section,
            T current,
            T defaults,
            Consumer<AbstractConfigListEntry<?>> sink
    ) {
        for (ConfigNode<T> node : section.children()) {
            String path = prefix.isEmpty() ? node.key() : prefix + "." + node.key();
            String translationKey = node.resolveTranslationKey(path);
            switch (node) {
                case ConfigNode.BooleanValue<T> opt -> sink.accept(withTooltip(
                        entries.startBooleanToggle(Component.translatable(PREFIX + translationKey), opt.getter().test(current))
                                .setDefaultValue(opt.getter().test(defaults))
                                .setSaveConsumer(v -> opt.setter().accept(current, v)),
                        translationKey).build());
                case ConfigNode.IntValue<T> opt -> {
                    IntFieldBuilder field = entries.startIntField(Component.translatable(PREFIX + translationKey), opt.getter().applyAsInt(current))
                            .setDefaultValue(opt.getter().applyAsInt(defaults))
                            .setSaveConsumer(v -> opt.setter().accept(current, v));
                    if (opt.min() > Integer.MIN_VALUE) {
                        field.setMin(opt.min());
                    }
                    if (opt.max() < Integer.MAX_VALUE) {
                        field.setMax(opt.max());
                    }
                    sink.accept(withTooltip(field, translationKey).build());
                }
                case ConfigNode.DoubleValue<T> opt -> {
                    DoubleFieldBuilder field = entries.startDoubleField(Component.translatable(PREFIX + translationKey), opt.getter().applyAsDouble(current))
                            .setDefaultValue(opt.getter().applyAsDouble(defaults))
                            .setSaveConsumer(v -> opt.setter().accept(current, v));
                    if (opt.min() > -Double.MAX_VALUE) {
                        field.setMin(opt.min());
                    }
                    if (opt.max() < Double.MAX_VALUE) {
                        field.setMax(opt.max());
                    }
                    sink.accept(withTooltip(field, translationKey).build());
                }
                case ConfigNode.StringValue<T> opt -> sink.accept(withTooltip(
                        entries.startStrField(Component.translatable(PREFIX + translationKey), opt.getter().apply(current))
                                .setDefaultValue(opt.getter().apply(defaults))
                                .setSaveConsumer(v -> opt.setter().accept(current, v)),
                        translationKey).build());
                case ConfigNode.ItemKey<T> opt -> sink.accept(withTooltip(
                        entries.startStrField(Component.translatable(PREFIX + translationKey), opt.getter().apply(current).asMinimalString())
                                .setDefaultValue(opt.getter().apply(defaults).asMinimalString())
                                .setErrorSupplier(ClothConfigScreen::validateItemKey)
                                .setSaveConsumer(v -> {
                                    Key parsed = parseKey(v);
                                    opt.setter().accept(current, parsed != null ? parsed : ItemTypeKeys.AIR);
                                }),
                        translationKey).build());
                case ConfigNode.OptionalKey<T> opt -> {
                    Key currentKey = opt.getter().apply(current);
                    Key defaultKey = opt.getter().apply(defaults);
                    sink.accept(withTooltip(
                            entries.startStrField(Component.translatable(PREFIX + translationKey), currentKey != null ? currentKey.asMinimalString() : "")
                                    .setDefaultValue(defaultKey != null ? defaultKey.asMinimalString() : "")
                                    .setErrorSupplier(ClothConfigScreen::validateOptionalKey)
                                    .setSaveConsumer(v -> opt.setter().accept(current, parseKey(v))),
                            translationKey).build());
                }
                case ConfigNode.Section<T, ?> opt -> {
                    if (opt.guiVisible()) {
                        addSubsection(entries, path, translationKey, opt, current, defaults, sink);
                    }
                }
            }
        }
    }

    private static <T, S> void addSubsection(
            ConfigEntryBuilder entries,
            String path,
            String translationKey,
            ConfigNode.Section<T, S> opt,
            T current,
            T defaults,
            Consumer<AbstractConfigListEntry<?>> sink
    ) {
        SubCategoryBuilder sub = entries.startSubCategory(Component.translatable(PREFIX + translationKey))
                .setExpanded(true);
        addSectionEntries(entries, path, opt.section(), opt.getter().apply(current), opt.getter().apply(defaults), sub::add);
        sink.accept(sub.build());
    }

    private static <T, A extends AbstractConfigListEntry<T>, B extends AbstractFieldBuilder<T, A, B>> B withTooltip(B builder, String key) {
        String tooltipKey = PREFIX + key + ".tooltip";
        if (Language.getInstance().has(tooltipKey)) {
            builder.setTooltip(Component.translatable(tooltipKey));
        }
        return builder;
    }

    private static Optional<Component> validateItemKey(String raw) {
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return Optional.of(Component.literal("Item ID cannot be empty"));
        }
        Identifier id = Identifier.tryParse(trimmed);
        if (id == null || !BuiltInRegistries.ITEM.containsKey(id)) {
            return Optional.of(Component.literal("Unknown item: " + trimmed));
        }
        return Optional.empty();
    }

    private static Optional<Component> validateOptionalKey(String raw) {
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || Key.parseable(trimmed)) {
            return Optional.empty();
        }
        return Optional.of(Component.literal("Invalid key: " + trimmed));
    }

    private static @Nullable Key parseKey(String raw) {
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        try {
            return Key.key(trimmed);
        } catch (InvalidKeyException e) {
            return null;
        }
    }
}
