package me.m56738.easyarmorstands;

import io.leangen.geantyref.TypeToken;
import me.m56738.easyarmorstands.api.EasyArmorStands;
import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.editor.layer.ElementSelectionLayer;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementDiscoverySource;
import me.m56738.easyarmorstands.api.element.ElementSpawnRequest;
import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.element.ElementTypeRegistry;
import me.m56738.easyarmorstands.api.element.EntityElementProvider;
import me.m56738.easyarmorstands.api.element.ReferenceProvider;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.clipboard.Clipboard;
import me.m56738.easyarmorstands.clipboard.ClipboardManager;
import me.m56738.easyarmorstands.command.ClipboardCommands;
import me.m56738.easyarmorstands.command.CommandBuilder;
import me.m56738.easyarmorstands.command.DisplayCommands;
import me.m56738.easyarmorstands.command.HistoryCommands;
import me.m56738.easyarmorstands.command.PropertyCommands;
import me.m56738.easyarmorstands.command.SessionCommands;
import me.m56738.easyarmorstands.command.annotation.PropertyPermission;
import me.m56738.easyarmorstands.command.global.DebugCommand;
import me.m56738.easyarmorstands.command.parser.ArgumentParserProvider;
import me.m56738.easyarmorstands.command.parser.BlockDataArgumentParser;
import me.m56738.easyarmorstands.command.parser.LayerValueArgumentParser;
import me.m56738.easyarmorstands.command.processor.ClipboardInjector;
import me.m56738.easyarmorstands.command.processor.ClipboardProcessor;
import me.m56738.easyarmorstands.command.processor.ElementInjector;
import me.m56738.easyarmorstands.command.processor.ElementProcessor;
import me.m56738.easyarmorstands.command.processor.ElementSelectionInjector;
import me.m56738.easyarmorstands.command.processor.ElementSelectionProcessor;
import me.m56738.easyarmorstands.command.processor.GroupProcessor;
import me.m56738.easyarmorstands.command.processor.PropertyPermissionBuilderModifier;
import me.m56738.easyarmorstands.command.processor.SessionInjector;
import me.m56738.easyarmorstands.command.processor.SessionProcessor;
import me.m56738.easyarmorstands.command.processor.ValueLayerInjector;
import me.m56738.easyarmorstands.command.requirement.CommandRequirementBuilderModifier;
import me.m56738.easyarmorstands.command.requirement.CommandRequirementPostProcessor;
import me.m56738.easyarmorstands.command.requirement.ElementRequirement;
import me.m56738.easyarmorstands.command.requirement.ElementSelectionRequirement;
import me.m56738.easyarmorstands.command.requirement.RequireElement;
import me.m56738.easyarmorstands.command.requirement.RequireElementSelection;
import me.m56738.easyarmorstands.command.requirement.RequireSession;
import me.m56738.easyarmorstands.command.requirement.SessionRequirement;
import me.m56738.easyarmorstands.command.sender.EasCommandSender;
import me.m56738.easyarmorstands.command.sender.EasPlayer;
import me.m56738.easyarmorstands.command.util.ElementSelection;
import me.m56738.easyarmorstands.config.EasConfig;
import me.m56738.easyarmorstands.config.serializer.EasSerializers;
import me.m56738.easyarmorstands.config.version.Transformations;
import me.m56738.easyarmorstands.config.version.game.GameVersionTransformation;
import me.m56738.easyarmorstands.dialog.DialogBuilder;
import me.m56738.easyarmorstands.editor.layer.ElementSelectionLayerImpl;
import me.m56738.easyarmorstands.editor.layer.EntityElementDiscoverySource;
import me.m56738.easyarmorstands.editor.layer.ValueLayer;
import me.m56738.easyarmorstands.element.ArmorStandElementType;
import me.m56738.easyarmorstands.element.DefaultEntityElementProvider;
import me.m56738.easyarmorstands.element.DefaultEntityElementType;
import me.m56738.easyarmorstands.element.DisplayElementType;
import me.m56738.easyarmorstands.element.ElementMenuPopulator;
import me.m56738.easyarmorstands.element.ElementSpawnRequestImpl;
import me.m56738.easyarmorstands.element.ElementTypeRegistryImpl;
import me.m56738.easyarmorstands.element.EntityElementKeys;
import me.m56738.easyarmorstands.element.EntityElementPopulator;
import me.m56738.easyarmorstands.element.EntityElementProviderRegistryImpl;
import me.m56738.easyarmorstands.element.InteractionElementType;
import me.m56738.easyarmorstands.element.MannequinElementType;
import me.m56738.easyarmorstands.element.ReferenceProviderImpl;
import me.m56738.easyarmorstands.element.SimpleEntityElementProvider;
import me.m56738.easyarmorstands.element.TextDisplayElementType;
import me.m56738.easyarmorstands.event.EventDispatcher;
import me.m56738.easyarmorstands.history.History;
import me.m56738.easyarmorstands.history.HistoryManager;
import me.m56738.easyarmorstands.lib.configurate.CommentedConfigurationNode;
import me.m56738.easyarmorstands.lib.configurate.ConfigurateException;
import me.m56738.easyarmorstands.lib.configurate.loader.HeaderMode;
import me.m56738.easyarmorstands.lib.configurate.serialize.TypeSerializerCollection;
import me.m56738.easyarmorstands.lib.configurate.util.MapFactories;
import me.m56738.easyarmorstands.lib.configurate.yaml.NodeStyle;
import me.m56738.easyarmorstands.lib.configurate.yaml.YamlConfigurationLoader;
import me.m56738.easyarmorstands.menu.Menu;
import me.m56738.easyarmorstands.menu.MenuButtonCollector;
import me.m56738.easyarmorstands.menu.MenuListener;
import me.m56738.easyarmorstands.menu.layout.MenuLayout;
import me.m56738.easyarmorstands.menu.layout.MenuLayoutRule;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.message.MessageManager;
import me.m56738.easyarmorstands.message.TranslationManager;
import me.m56738.easyarmorstands.particle.ParticleProviderFactory;
import me.m56738.easyarmorstands.platform.Platform;
import me.m56738.easyarmorstands.platform.block.Block;
import me.m56738.easyarmorstands.platform.block.BlockData;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandRegistrar;
import me.m56738.easyarmorstands.platform.entity.BlockDisplay;
import me.m56738.easyarmorstands.platform.entity.Entity;
import me.m56738.easyarmorstands.platform.entity.EntityType;
import me.m56738.easyarmorstands.platform.entity.ItemDisplay;
import me.m56738.easyarmorstands.platform.entity.Player;
import me.m56738.easyarmorstands.platform.entity.TextDisplay;
import me.m56738.easyarmorstands.platform.event.EventType;
import me.m56738.easyarmorstands.platform.inventory.EquipmentSlot;
import me.m56738.easyarmorstands.platform.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.reference.Holder;
import me.m56738.easyarmorstands.property.TrackedPropertyContainer;
import me.m56738.easyarmorstands.property.type.DefaultPropertyTypes;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import me.m56738.easyarmorstands.registry.EntityTypeKeys;
import me.m56738.easyarmorstands.registry.ItemTypeKeys;
import me.m56738.easyarmorstands.session.SessionImpl;
import me.m56738.easyarmorstands.session.SessionListener;
import me.m56738.easyarmorstands.session.SessionManagerImpl;
import me.m56738.easyarmorstands.session.SessionToolProvider;
import me.m56738.easyarmorstands.session.context.ClickContextImpl;
import net.kyori.adventure.key.InvalidKeyException;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.annotations.AnnotationParser;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.exception.InvalidCommandSenderException;
import org.incendo.cloud.help.result.CommandEntry;
import org.incendo.cloud.injection.ParameterInjector;
import org.incendo.cloud.minecraft.extras.MinecraftExceptionHandler;
import org.incendo.cloud.minecraft.extras.MinecraftHelp;
import org.incendo.cloud.minecraft.extras.RichDescription;
import org.incendo.cloud.minecraft.extras.parser.TextColorParser;
import org.incendo.cloud.minecraft.extras.suggestion.ComponentTooltipSuggestion;
import org.incendo.cloud.services.type.ConsumerService;
import org.incendo.cloud.suggestion.Suggestion;
import org.incendo.cloud.suggestion.SuggestionProvider;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Objects;
import java.util.concurrent.Callable;

@NullMarked
public abstract class EasyArmorStandsCommon implements EasyArmorStands {
    private static final MiniMessage miniMessage = MiniMessage.builder()
            .emitVirtuals(true)
            .build();

    private final TypeSerializerCollection serializers;
    private final TranslationManager translationManager;
    private final Platform platform;
    private final CommandManager<EasCommandSender> commandManager;
    private EasConfig config = new EasConfig();
    private @Nullable MessageManager messageManager;
    private @Nullable ReferenceProvider referenceProvider;
    private @Nullable ElementTypeRegistryImpl elementTypeRegistry;
    private @Nullable PropertyTypeRegistryImpl propertyTypeRegistry;
    private @Nullable EntityElementProviderRegistryImpl entityElementProviderRegistry;
    private @Nullable SessionManagerImpl sessionManager;
    private @Nullable HistoryManager historyManager;
    private @Nullable ClipboardManager clipboardManager;

    public EasyArmorStandsCommon(
            TranslationManager translationManager,
            Platform platform, CommandManager<EasCommandSender> commandManager) {
        this.platform = platform;
        this.translationManager = translationManager;
        this.commandManager = commandManager;
        this.serializers = EasSerializers.serializers(platform);

        MenuListener menuListener = new MenuListener(this);
        platform.getEventBus().subscribe(EventType.MENU_CLICK, menuListener);
        platform.getEventBus().subscribe(EventType.MENU_DRAG, menuListener);

        SessionListener sessionListener = new SessionListener(this);
        platform.getEventBus().subscribe(EventType.MENU_CLOSE, sessionListener);
        platform.getEventBus().subscribe(EventType.PLAYER_ADD, sessionListener);
        platform.getEventBus().subscribe(EventType.PLAYER_DESTROY_ENTITY, sessionListener);
        platform.getEventBus().subscribe(EventType.PLAYER_DROP_ITEM, sessionListener);
        platform.getEventBus().subscribe(EventType.PLAYER_LEFT_CLICK_BLOCK, sessionListener);
        platform.getEventBus().subscribe(EventType.PLAYER_LEFT_CLICK, sessionListener);
        platform.getEventBus().subscribe(EventType.PLAYER_LEFT_CLICK_ENTITY, sessionListener);
        platform.getEventBus().subscribe(EventType.PLAYER_PICK_UP_ITEM, sessionListener);
        platform.getEventBus().subscribe(EventType.PLAYER_PLACED_ENTITY, sessionListener);
        platform.getEventBus().subscribe(EventType.PLAYER_REMOVE, sessionListener);
        platform.getEventBus().subscribe(EventType.PLAYER_REPLACE, sessionListener);
        platform.getEventBus().subscribe(EventType.PLAYER_RIGHT_CLICK_BLOCK, sessionListener);
        platform.getEventBus().subscribe(EventType.PLAYER_RIGHT_CLICK, sessionListener);
        platform.getEventBus().subscribe(EventType.PLAYER_RIGHT_CLICK_ENTITY, sessionListener);
        platform.getEventBus().subscribe(EventType.PLAYER_SWAP_HANDS, sessionListener);
        platform.getEventBus().subscribe(EventType.PLAYER_SWITCH_SELECTED_SLOT, sessionListener);
    }

    public static void registerCommands(CommandManager<EasCommandSender> commandManager, ArgumentParserProvider parserProvider, ClassLoader classLoader, Holder<EasyArmorStandsCommon> holder) {
        commandManager.parserRegistry().registerSuggestionProvider("help_queries",
                SuggestionProvider.blocking((ctx, _) -> commandManager.createHelpHandler()
                        .queryRootIndex(ctx.sender())
                        .entries()
                        .stream()
                        .map(EasyArmorStandsCommon::createSuggestion)
                        .toList()));
        commandManager.parserRegistry().registerNamedParserSupplier("node_value",
                _ -> new LayerValueArgumentParser<>());
        commandManager.parserRegistry().registerParserSupplier(TypeToken.get(TextColor.class),
                _ -> new TextColorParser<>());
        commandManager.parserRegistry().registerParserSupplier(TypeToken.get(BlockData.class),
                _ -> new BlockDataArgumentParser<>());

        commandManager.parserRegistry().registerParser(parserProvider.locationParser());
        commandManager.parserRegistry().registerParser(parserProvider.singleEntitySelector());
        commandManager.parserRegistry().registerParser(parserProvider.multipleEntitySelector());
        commandManager.parserRegistry().registerParser(parserProvider.multiplePlayerSelector());

        AnnotationParser<EasCommandSender> annotationParser = new AnnotationParser<>(commandManager, EasCommandSender.class);
        annotationParser.descriptionMapper(RichDescription::translatable);

        annotationParser.registerBuilderModifier(RequireSession.class, new CommandRequirementBuilderModifier<>(_ -> new SessionRequirement()));
        annotationParser.registerBuilderModifier(RequireElement.class, new CommandRequirementBuilderModifier<>(_ -> new ElementRequirement()));
        annotationParser.registerBuilderModifier(RequireElementSelection.class, new CommandRequirementBuilderModifier<>(_ -> new ElementSelectionRequirement()));

        annotationParser.registerBuilderModifier(PropertyPermission.class, new PropertyPermissionBuilderModifier(holder));
        annotationParser.parse(new SessionCommands());
        annotationParser.parse(new HistoryCommands());
        annotationParser.parse(new ClipboardCommands());
        annotationParser.parse(new DisplayCommands());
        try {
            annotationParser.parseContainers(classLoader);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        PropertyCommands.register(commandManager, parserProvider);

        commandManager.registerCommandPreProcessor(context -> {
            if (!holder.isValid()) {
                context.commandContext().sender().sendMessage(Component.text("EasyArmorStands failed to load", NamedTextColor.RED));
                ConsumerService.interrupt();
            }
        });
    }

    private static Suggestion createSuggestion(CommandEntry<EasCommandSender> entry) {
        Description description = entry.command().commandDescription().description();
        String syntax = entry.syntax();
        Component tooltip;
        if (description instanceof RichDescription richDescription) {
            tooltip = richDescription.contents();
        } else if (!description.isEmpty()) {
            tooltip = Component.text(description.textDescription());
        } else {
            return Suggestion.suggestion(syntax);
        }
        return ComponentTooltipSuggestion.suggestion(syntax, tooltip);
    }

    public static <S> void registerCommands(CommandRegistrar<S> registrar, CommandAdapter<S> adapter, Holder<EasyArmorStandsCommon> holder) {
        CommandBuilder<S> builder = new CommandBuilder<>();
        builder.register(new DebugCommand<>(adapter, holder));
        registrar.register(builder.build());
    }

    public abstract String getVersion();

    public abstract ParticleProviderFactory particleProviderFactory();

    public abstract SessionToolProvider sessionToolProvider();

    public abstract Path getConfigFolder();

    public abstract ComponentLogger getLogger();

    public abstract ClassLoader getClassLoader();

    public abstract EventDispatcher eventDispatcher();

    public ClipboardManager clipboardManager() {
        if (clipboardManager == null) {
            throw new IllegalStateException();
        }
        return clipboardManager;
    }

    public static MiniMessage miniMessage() {
        return miniMessage;
    }

    @Override
    public Platform platform() {
        return platform;
    }

    public void onLoad() {
        EntityTypeKeys.validate(platform);
        ItemTypeKeys.validate(platform);

        referenceProvider = new ReferenceProviderImpl(platform);
        elementTypeRegistry = new ElementTypeRegistryImpl();
        propertyTypeRegistry = new PropertyTypeRegistryImpl();
        entityElementProviderRegistry = new EntityElementProviderRegistryImpl(this);

        new DefaultPropertyTypes(propertyTypeRegistry);

        ArmorStandElementType armorStandElementType = new ArmorStandElementType(this);
        elementTypeRegistry.register(armorStandElementType);
        entityElementProviderRegistry.register(new SimpleEntityElementProvider<>(this, armorStandElementType));

        MannequinElementType mannequinElementType = new MannequinElementType(this);
        elementTypeRegistry.register(mannequinElementType);
        entityElementProviderRegistry.register(new SimpleEntityElementProvider<>(this, mannequinElementType));

        DisplayElementType<ItemDisplay> itemDisplayType = new DisplayElementType<>(this, platform.getEntityType(EntityTypeKeys.ITEM_DISPLAY), ItemDisplay.class);
        elementTypeRegistry.register(itemDisplayType);
        entityElementProviderRegistry.register(new SimpleEntityElementProvider<>(this, itemDisplayType));

        DisplayElementType<BlockDisplay> blockDisplayType = new DisplayElementType<>(this, platform.getEntityType(EntityTypeKeys.BLOCK_DISPLAY), BlockDisplay.class);
        elementTypeRegistry.register(blockDisplayType);
        entityElementProviderRegistry.register(new SimpleEntityElementProvider<>(this, blockDisplayType));

        DisplayElementType<TextDisplay> textDisplayType = new TextDisplayElementType(this);
        elementTypeRegistry.register(textDisplayType);
        entityElementProviderRegistry.register(new SimpleEntityElementProvider<>(this, textDisplayType));

        InteractionElementType interactionType = new InteractionElementType(this);
        elementTypeRegistry.register(interactionType);
        entityElementProviderRegistry.register(new SimpleEntityElementProvider<>(this, interactionType));

        for (EntityType entityType : platform.getEntityTypes()) {
            if (elementTypeRegistry.getOrNull(entityType.key()) != null) {
                continue;
            }
            DefaultEntityElementType<Entity> type = new DefaultEntityElementType<>(this, entityType, Entity.class);
            elementTypeRegistry.register(type);
            entityElementProviderRegistry.register(new DefaultEntityElementProvider<>(this, type));
        }

        loadConfig();
        messageManager = new MessageManager();
        messageManager.load(config);

        sessionManager = new SessionManagerImpl(eventDispatcher(), sessionToolProvider(), this);
        historyManager = new HistoryManager(this);
        clipboardManager = new ClipboardManager(this);

        MinecraftExceptionHandler.<EasCommandSender>createNative()
                .defaultArgumentParsingHandler()
                .defaultInvalidSyntaxHandler()
                .defaultNoPermissionHandler()
                .defaultCommandExecutionHandler()
                .defaultInvalidSenderHandler()
                .handler(InvalidCommandSenderException.class,
                        (_, _) -> Message.error("easyarmorstands.error.not-a-player"))
                .registerTo(commandManager);

        MinecraftHelp<EasCommandSender> help = MinecraftHelp.createNative("/eas help", commandManager);

        commandManager.parameterInjectorRegistry()
                .registerInjector(EasyArmorStandsCommon.class, ParameterInjector.constantInjector(this))
                .registerInjector(Platform.class, ParameterInjector.constantInjector(platform))
                .registerInjector(ValueLayer.class, new ValueLayerInjector())
                .registerInjector(SessionImpl.class, new SessionInjector())
                .registerInjector(Clipboard.class, new ClipboardInjector())
                .registerInjector(Element.class, new ElementInjector())
                .registerInjector(ElementSelection.class, new ElementSelectionInjector())
                .registerInjector(ElementTypeRegistry.class, ParameterInjector.constantInjector(elementTypeRegistry))
                .registerInjector(new TypeToken<>() {
                }, ParameterInjector.constantInjector(help));

        commandManager.registerCommandPreProcessor(new ElementSelectionProcessor(this));
        commandManager.registerCommandPreProcessor(new GroupProcessor());
        commandManager.registerCommandPreProcessor(new ElementProcessor());
        commandManager.registerCommandPreProcessor(new SessionProcessor());
        commandManager.registerCommandPreProcessor(new ClipboardProcessor());

        commandManager.registerCommandPostProcessor(new CommandRequirementPostProcessor());
    }

    private Callable<BufferedReader> getDefaultConfigSource(String name) {
        return () -> {
            InputStream resource = getClassLoader().getResourceAsStream(name);
            if (resource == null) {
                throw new FileNotFoundException(name);
            }
            return new BufferedReader(new InputStreamReader(resource, StandardCharsets.UTF_8));
        };
    }

    public void onDisable() {
        sessionManager.stopAllSessions();
    }

    public void reload() {
        loadConfig();
        messageManager.load(config);
        translationManager.load(getConfigFolder(), getLogger());
        for (SessionImpl session : sessionManager.getAllSessions()) {
            if (session.getLayer() instanceof ElementSelectionLayerImpl layer) {
                layer.refresh();
            }
        }
    }

    private void loadConfig() {
        loadConfig("config.yml", new ConfigProcessor() {
            @Override
            public void process(CommentedConfigurationNode node) throws ConfigurateException {
                GameVersionTransformation.config(platform).apply(node);
                Transformations.config().apply(node);
            }

            @Override
            public void apply(CommentedConfigurationNode node) throws ConfigurateException {
                config = node.get(EasConfig.class);
            }
        });
    }

    private void loadConfig(String name, ConfigProcessor configProcessor) {
        try {
            loadMergedConfig(name, configProcessor, true);
            return;
        } catch (ConfigurateException e) {
            getLogger().error("Failed to load {}: {}", name, e.getMessage());
        } catch (Exception e) {
            getLogger().error("Failed to load {}", name, e);
        }

        try {
            loadDefaultConfig(name, configProcessor);
        } catch (ConfigurateException e) {
            getLogger().error("Failed to load default {}", name, e);
        }
    }

    private CommentedConfigurationNode loadMergedConfig(String name, ConfigProcessor configProcessor, boolean create) throws ConfigurateException {
        CommentedConfigurationNode defaultNode = loadDefaultConfig(name, new ConfigProcessor() {
            @Override
            public void process(CommentedConfigurationNode node) throws ConfigurateException {
                configProcessor.process(node);
            }

            @Override
            public void apply(CommentedConfigurationNode node) {
            }
        });

        YamlConfigurationLoader loader = YamlConfigurationLoader.builder()
                .nodeStyle(NodeStyle.BLOCK)
                .indent(2)
                .headerMode(HeaderMode.PRESET)
                .defaultOptions(o -> o
                        .serializers(b -> b.registerAll(serializers))
                        .mapFactory(MapFactories.sortedNatural())
                        .header(defaultNode.options().header())
                        .shouldCopyDefaults(false))
                .path(getConfigFolder().resolve(name))
                .build();

        CommentedConfigurationNode node = loader.load();
        boolean exists = !node.empty();

        if (exists) {
            configProcessor.process(node);
        }

        node.mergeFrom(defaultNode);

        configProcessor.apply(node);

        if (exists || create) {
            loader.save(node);
        }

        return node;
    }

    private CommentedConfigurationNode loadDefaultConfig(String name, ConfigProcessor configProcessor) throws ConfigurateException {
        YamlConfigurationLoader defaultLoader = YamlConfigurationLoader.builder()
                .defaultOptions(o -> o.serializers(b -> b.registerAll(serializers)))
                .source(getDefaultConfigSource(name))
                .build();

        CommentedConfigurationNode node = defaultLoader.load();

        if (!node.empty()) {
            configProcessor.process(node);
        }
        configProcessor.apply(node);

        return node;
    }

    public History getHistory(Player player) {
        return historyManager.getHistory(player);
    }

    public Clipboard getClipboard(Player player) {
        return clipboardManager.getClipboard(player);
    }

    public HistoryManager historyManager() {
        return historyManager;
    }

    public CommandManager<EasCommandSender> getCommandManager() {
        return commandManager;
    }

    public EasConfig getConfiguration() {
        return config;
    }

    public void openSpawnMenu(Player player) {
        MenuButtonCollector collector = new MenuButtonCollector();
        new EntityElementPopulator(platform()).populateSpawnMenu(this, collector, player);
        eventDispatcher().dispatchSpawnMenuOpen(player, collector);
        Menu menu = MenuLayout.createSimple(this).createMenu(Component.translatable("easyarmorstands.menu.spawn.title"), player.locale(), collector.getButtons());
        player.openInventory(menu.getInventory());
    }

    public abstract Menu createColorPicker(Player player, Property<ItemStack> property);

    public abstract boolean isColorPickerSupported(ItemStack item);

    public void openElementMenu(Player player, Element element) {
        MenuButtonCollector collector = new MenuButtonCollector();
        PropertyContainer properties = new TrackedPropertyContainer(this, element, new EasPlayer(this, player));
        new ElementMenuPopulator(this).populateMenu(element, collector, player, properties);
        eventDispatcher().dispatchElementMenuOpen(player, element, collector, properties);
        MenuLayout layout;
        if (collector.getButtons().stream()
                .anyMatch(MenuLayoutRule.equipmentSlot(EquipmentSlot.HEAD)::matches)) {
            layout = MenuLayout.createEquipment(this);
        } else {
            layout = MenuLayout.createDefault(this);
        }
        Menu menu = layout.createMenu(element.getType().getDisplayName(), player.locale(), collector.getButtons());
        player.openInventory(menu.getInventory());
    }

    @Override
    public EntityElementProviderRegistryImpl entityElementProviderRegistry() {
        return entityElementProviderRegistry;
    }

    @Override
    public SessionManagerImpl sessionManager() {
        return Objects.requireNonNull(sessionManager);
    }

    @Override
    public ElementSpawnRequest elementSpawnRequest(ElementType type) {
        return new ElementSpawnRequestImpl(this, type);
    }

    @Override
    public ElementTypeRegistry elementTypeRegistry() {
        return elementTypeRegistry;
    }

    @Override
    public PropertyTypeRegistryImpl propertyTypeRegistry() {
        return Objects.requireNonNull(propertyTypeRegistry);
    }

    @Override
    public @Nullable Element getElement(Entity entity) {
        if (!entity.isValid()) {
            return null;
        }
        if (particleProviderFactory().isParticle(entity)) {
            return null;
        }
        return entityElementProviderRegistry.getElement(entity);
    }

    @Override
    public void refreshEntity(Entity entity) {
        for (SessionImpl session : sessionManager.getAllSessions()) {
            ElementSelectionLayer layer = session.findLayer(ElementSelectionLayer.class);
            if (layer != null) {
                for (ElementDiscoverySource source : layer.getSources()) {
                    if (source instanceof EntityElementDiscoverySource entitySource) {
                        layer.refreshEntry(entitySource.getEntry(entity));
                    }
                }
            }
        }
    }

    public ReferenceProvider referenceProvider() {
        return referenceProvider;
    }

    public DialogBuilder createDialogBuilder(Player player) {
        return new DialogBuilder(platform.getDialogFactory(), player.locale());
    }

    @SuppressWarnings("PatternValidation")
    public @Nullable Key getEntityElementProvider(Entity entity) {
        String providerName = entity.getCustomDataString(EntityElementKeys.ELEMENT_TYPE);
        if (providerName == null) {
            return null;
        }
        try {
            return Key.key(providerName);
        } catch (InvalidKeyException e) {
            return null;
        }
    }

    @Override
    public void setEntityElementProvider(Entity entity, @Nullable EntityElementProvider provider) {
        setEntityElementType(entity, provider != null ? provider.key() : null);
    }

    public void setEntityElementType(Entity entity, @Nullable Key key) {
        if (key != null) {
            entity.setCustomDataString(EntityElementKeys.ELEMENT_TYPE, key.asString());
        } else {
            entity.removeCustomData(EntityElementKeys.ELEMENT_TYPE);
        }

    }

    public abstract ItemStack createEntitySpawnEgg(Entity entity);

    public abstract boolean isIgnored(Entity entity);

    public void update() {
        if (sessionManager != null) {
            sessionManager.update();
        }
    }

    public boolean handleClick(Player player, ClickContext.Type type, @Nullable Entity entity, @Nullable Block block) {
        if (sessionManager == null) {
            return false;
        }
        SessionImpl session = sessionManager.getSession(player);
        if (session != null) {
            return session.handleClick(new ClickContextImpl(session.eyeRay(), type, entity, block));
        }
        if (type == ClickContext.Type.RIGHT_CLICK && sessionManager.isHoldingTool(player)) {
            session = sessionManager.startSession(player);
            session.setToolRequired(true);
            return true;
        }
        return false;
    }

    public void handleSwitchSlot(Player player) {
        if (sessionManager == null) {
            return;
        }
        sessionManager.updateHeldItem(player);
    }

    private interface ConfigProcessor {
        void process(CommentedConfigurationNode node) throws ConfigurateException;

        void apply(CommentedConfigurationNode node) throws ConfigurateException;
    }
}
