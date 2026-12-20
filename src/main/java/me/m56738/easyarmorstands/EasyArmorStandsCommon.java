package me.m56738.easyarmorstands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.m56738.easyarmorstands.api.EasyArmorStands;
import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.editor.tool.ToolFactory;
import me.m56738.easyarmorstands.api.element.ElementTypeRegistry;
import me.m56738.easyarmorstands.api.element.EntityElementResolver;
import me.m56738.easyarmorstands.api.element.ReferenceProvider;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainerFactory;
import me.m56738.easyarmorstands.clipboard.Clipboard;
import me.m56738.easyarmorstands.clipboard.ClipboardManager;
import me.m56738.easyarmorstands.command.CommandBuilder;
import me.m56738.easyarmorstands.command.global.ClipboardCommand;
import me.m56738.easyarmorstands.command.global.DebugCommand;
import me.m56738.easyarmorstands.command.global.GiveCommand;
import me.m56738.easyarmorstands.command.global.HistoryCommand;
import me.m56738.easyarmorstands.command.global.RedoCommand;
import me.m56738.easyarmorstands.command.global.RegisterCommand;
import me.m56738.easyarmorstands.command.global.ReloadCommand;
import me.m56738.easyarmorstands.command.global.SpawnCommand;
import me.m56738.easyarmorstands.command.global.UndoCommand;
import me.m56738.easyarmorstands.command.global.UnregisterCommand;
import me.m56738.easyarmorstands.command.global.VersionCommand;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.command.session.AlignCommand;
import me.m56738.easyarmorstands.command.session.BlockCommand;
import me.m56738.easyarmorstands.command.session.BoxCommand;
import me.m56738.easyarmorstands.command.session.BrightnessCommand;
import me.m56738.easyarmorstands.command.session.CanTickCommand;
import me.m56738.easyarmorstands.command.session.CloneCommand;
import me.m56738.easyarmorstands.command.session.CopyCommand;
import me.m56738.easyarmorstands.command.session.DescriptionCommand;
import me.m56738.easyarmorstands.command.session.DestroyCommand;
import me.m56738.easyarmorstands.command.session.EntityGroupSelector;
import me.m56738.easyarmorstands.command.session.GlowCommand;
import me.m56738.easyarmorstands.command.session.InfoCommand;
import me.m56738.easyarmorstands.command.session.NameCommand;
import me.m56738.easyarmorstands.command.session.OpenCommand;
import me.m56738.easyarmorstands.command.session.PasteCommand;
import me.m56738.easyarmorstands.command.session.PitchCommand;
import me.m56738.easyarmorstands.command.session.PositionCommand;
import me.m56738.easyarmorstands.command.session.ResetCommand;
import me.m56738.easyarmorstands.command.session.ScaleCommand;
import me.m56738.easyarmorstands.command.session.SelectCommand;
import me.m56738.easyarmorstands.command.session.SetCommand;
import me.m56738.easyarmorstands.command.session.ShearCommand;
import me.m56738.easyarmorstands.command.session.SnapCommand;
import me.m56738.easyarmorstands.command.session.TagCommand;
import me.m56738.easyarmorstands.command.session.TextCommand;
import me.m56738.easyarmorstands.command.session.ViewRangeCommand;
import me.m56738.easyarmorstands.command.session.YawCommand;
import me.m56738.easyarmorstands.config.EasConfig;
import me.m56738.easyarmorstands.config.serializer.EasSerializers;
import me.m56738.easyarmorstands.config.version.Transformations;
import me.m56738.easyarmorstands.config.version.game.GameVersionTransformation;
import me.m56738.easyarmorstands.dialog.DialogBuilder;
import me.m56738.easyarmorstands.editor.layer.ElementSelectionLayerImpl;
import me.m56738.easyarmorstands.editor.tool.ToolFactoryImpl;
import me.m56738.easyarmorstands.element.ArmorStandElementType;
import me.m56738.easyarmorstands.element.DefaultEntityElementProvider;
import me.m56738.easyarmorstands.element.DefaultEntityElementType;
import me.m56738.easyarmorstands.element.DisplayElementType;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.element.ElementTypeRegistryImpl;
import me.m56738.easyarmorstands.element.EntityElementPopulator;
import me.m56738.easyarmorstands.element.EntityElementProviderRegistryImpl;
import me.m56738.easyarmorstands.element.EntityElementResolverImpl;
import me.m56738.easyarmorstands.element.InteractionElementType;
import me.m56738.easyarmorstands.element.MannequinElementType;
import me.m56738.easyarmorstands.element.ReferenceProviderImpl;
import me.m56738.easyarmorstands.element.SimpleEntityElementProvider;
import me.m56738.easyarmorstands.element.TextDisplayElementType;
import me.m56738.easyarmorstands.event.EventDispatcher;
import me.m56738.easyarmorstands.formatter.ValueFormattersImpl;
import me.m56738.easyarmorstands.history.History;
import me.m56738.easyarmorstands.history.HistoryManager;
import me.m56738.easyarmorstands.history.action.ActionFactory;
import me.m56738.easyarmorstands.lib.configurate.BasicConfigurationNode;
import me.m56738.easyarmorstands.lib.configurate.CommentedConfigurationNode;
import me.m56738.easyarmorstands.lib.configurate.ConfigurateException;
import me.m56738.easyarmorstands.lib.configurate.ConfigurationNode;
import me.m56738.easyarmorstands.lib.configurate.loader.HeaderMode;
import me.m56738.easyarmorstands.lib.configurate.serialize.TypeSerializerCollection;
import me.m56738.easyarmorstands.lib.configurate.util.MapFactories;
import me.m56738.easyarmorstands.lib.configurate.yaml.NodeStyle;
import me.m56738.easyarmorstands.lib.configurate.yaml.YamlConfigurationLoader;
import me.m56738.easyarmorstands.menu.Menu;
import me.m56738.easyarmorstands.menu.MenuButtonCollector;
import me.m56738.easyarmorstands.menu.MenuListener;
import me.m56738.easyarmorstands.menu.MenuManagerImpl;
import me.m56738.easyarmorstands.menu.layout.MenuLayout;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.message.MessageManager;
import me.m56738.easyarmorstands.message.TranslationManager;
import me.m56738.easyarmorstands.particle.ParticleProviderFactory;
import me.m56738.easyarmorstands.platform.Platform;
import me.m56738.easyarmorstands.platform.api.block.Block;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandRegistrar;
import me.m56738.easyarmorstands.platform.entity.PlatformBlockDisplay;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformEntityType;
import me.m56738.easyarmorstands.platform.entity.PlatformItemDisplay;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.entity.PlatformTextDisplay;
import me.m56738.easyarmorstands.platform.event.EventType;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemStack;
import me.m56738.easyarmorstands.platform.reference.Holder;
import me.m56738.easyarmorstands.property.PropertyContainerFactoryImpl;
import me.m56738.easyarmorstands.property.type.DefaultPropertyTypes;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import me.m56738.easyarmorstands.registry.EntityTypeKeys;
import me.m56738.easyarmorstands.registry.ItemTypeKeys;
import me.m56738.easyarmorstands.session.SessionImpl;
import me.m56738.easyarmorstands.session.SessionListener;
import me.m56738.easyarmorstands.session.SessionManagerImpl;
import me.m56738.easyarmorstands.session.SessionToolProvider;
import me.m56738.easyarmorstands.session.context.ClickContextImpl;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import net.kyori.adventure.text.minimessage.MiniMessage;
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
import java.util.function.BiConsumer;

@NullMarked
public abstract class EasyArmorStandsCommon implements EasyArmorStands {
    private static final MiniMessage miniMessage = MiniMessage.builder()
            .emitVirtuals(true)
            .build();

    private final TypeSerializerCollection serializers;
    private final TranslationManager translationManager;
    private final Platform platform;
    private final ToolFactory toolFactory = new ToolFactoryImpl(this);
    private EasConfig config = new EasConfig();
    private ConfigurationNode configNode = BasicConfigurationNode.root();
    private @Nullable MessageManager messageManager;
    private @Nullable ReferenceProvider referenceProvider;
    private @Nullable ElementTypeRegistryImpl elementTypeRegistry;
    private @Nullable PropertyTypeRegistryImpl propertyTypeRegistry;
    private @Nullable EntityElementProviderRegistryImpl entityElementProviderRegistry;
    private @Nullable SessionManagerImpl sessionManager;
    private final ValueFormattersImpl valueFormatters = new ValueFormattersImpl();
    private final MenuManagerImpl menuManager = new MenuManagerImpl(this);
    private @Nullable PropertyContainerFactoryImpl propertyContainerFactory;
    private @Nullable ElementAccessChecker elementAccessChecker;
    private @Nullable EntityElementResolverImpl entityElementResolver;
    private @Nullable HistoryManager historyManager;
    private @Nullable ClipboardManager clipboardManager;

    public EasyArmorStandsCommon(
            TranslationManager translationManager,
            Platform platform) {
        this.platform = platform;
        this.translationManager = translationManager;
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

    public static <S> void registerCommands(CommandRegistrar<S> registrar, CommandAdapter<S> adapter, Holder<EasyArmorStandsCommon> holder,
                                            BiConsumer<CommandBuilder<S>, SelectionResolver<S>> platformCommands) {
        LiteralArgumentBuilder<S> root = adapter.literal("eas");
        CommandBuilder<S> builder = new CommandBuilder<>(root);
        SelectionResolver<S> resolver = new SelectionResolver<>(adapter,
                holder.map(EasyArmorStandsCommon::sessionManager),
                holder.map(EasyArmorStandsCommon::propertyContainerFactory),
                holder.map(EasyArmorStandsCommon::propertyTypeRegistry));

        GiveCommand<S> giveCommand = new GiveCommand<>(adapter,
                holder.map(EasyArmorStandsCommon::sessionManager),
                holder.map(EasyArmorStandsCommon::sessionToolProvider));
        builder.register(giveCommand);
        root.executes(giveCommand::giveSelf);

        builder.register(new DebugCommand<>(adapter, holder));
        builder.register(new SpawnCommand<>(adapter, holder));
        builder.register(new VersionCommand<>(adapter, holder));
        builder.register(new ReloadCommand<>(adapter, holder));
        builder.register(new AlignCommand<>(adapter, resolver));
        builder.register(new RegisterCommand<>(adapter, holder.map(EasyArmorStandsCommon::entityElementResolver)));
        builder.register(new UnregisterCommand<>(adapter, holder.map(EasyArmorStandsCommon::entityElementResolver)));
        builder.register(new ClipboardCommand<>(adapter, holder.map(EasyArmorStandsCommon::clipboardManager), holder.map(EasyArmorStandsCommon::propertyTypeRegistry)));
        builder.register(new HistoryCommand<>(adapter, holder.map(EasyArmorStandsCommon::historyManager)));
        builder.register(new UndoCommand<>(adapter, holder.map(EasyArmorStandsCommon::historyManager)));
        builder.register(new RedoCommand<>(adapter, holder.map(EasyArmorStandsCommon::historyManager)));
        builder.register(new OpenCommand<>(adapter, resolver, holder.map(EasyArmorStandsCommon::entityElementResolver)));
        builder.register(new InfoCommand<>(adapter, resolver));
        builder.register(new ResetCommand<>(adapter, resolver));
        builder.register(new NameCommand<>(adapter, resolver, holder.map(EasyArmorStandsCommon::propertyTypeRegistry)));
        builder.register(new DescriptionCommand<>(adapter, resolver, holder.map(EasyArmorStandsCommon::propertyTypeRegistry)));
        builder.register(new CanTickCommand<>(adapter, resolver, holder.map(EasyArmorStandsCommon::propertyTypeRegistry)));
        builder.register(new ScaleCommand<>(adapter, resolver, holder.map(EasyArmorStandsCommon::propertyTypeRegistry)));
        builder.register(new PositionCommand<>(adapter, resolver, holder.map(EasyArmorStandsCommon::propertyTypeRegistry)));
        builder.register(new YawCommand<>(adapter, resolver));
        builder.register(new PitchCommand<>(adapter, resolver));
        builder.register(new BlockCommand<>(adapter, resolver, holder.map(EasyArmorStandsCommon::propertyTypeRegistry)));
        EntityGroupSelector<S> groupSelector = new EntityGroupSelector<>(adapter, resolver,
                holder.map(EasyArmorStandsCommon::elementAccessChecker),
                holder.map(EasyArmorStandsCommon::entityElementResolver),
                holder.map(EasyArmorStandsCommon::getConfiguration));
        builder.register(new TagCommand<>(adapter, resolver,
                holder.map(EasyArmorStandsCommon::elementAccessChecker),
                holder.map(EasyArmorStandsCommon::entityElementResolver),
                groupSelector));
        builder.register(new SelectCommand<>(adapter, groupSelector));
        builder.register(new CloneCommand<>(adapter, resolver,
                holder.map(EasyArmorStandsCommon::elementAccessChecker),
                holder.map(EasyArmorStandsCommon::historyManager),
                holder.map(EasyArmorStandsCommon::actionFactory)));
        builder.register(new DestroyCommand<>(adapter, resolver,
                holder.map(EasyArmorStandsCommon::elementAccessChecker),
                holder.map(EasyArmorStandsCommon::historyManager),
                holder.map(EasyArmorStandsCommon::actionFactory)));
        builder.register(new SnapCommand<>(adapter, resolver));
        builder.register(new SetCommand<>(adapter, resolver));
        builder.register(new CopyCommand<>(adapter, resolver, holder.map(EasyArmorStandsCommon::clipboardManager)));
        builder.register(new PasteCommand<>(adapter, resolver, holder.map(EasyArmorStandsCommon::clipboardManager)));
        builder.register(new BrightnessCommand<>(adapter, resolver, holder.map(EasyArmorStandsCommon::propertyTypeRegistry)));
        builder.register(new BoxCommand<>(adapter, resolver, holder.map(EasyArmorStandsCommon::propertyTypeRegistry)));
        builder.register(new TextCommand<>(adapter, resolver, holder.map(EasyArmorStandsCommon::propertyTypeRegistry)));
        builder.register(new GlowCommand<>(adapter, resolver, holder.map(EasyArmorStandsCommon::propertyTypeRegistry)));
        builder.register(new ShearCommand<>(adapter, resolver, holder.map(EasyArmorStandsCommon::propertyTypeRegistry)));
        builder.register(new ViewRangeCommand<>(adapter, resolver, holder.map(EasyArmorStandsCommon::propertyTypeRegistry)));
        platformCommands.accept(builder, resolver);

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

    public Platform platform() {
        return platform;
    }

    public void onLoad() {
        EntityTypeKeys.validate(platform);
        ItemTypeKeys.validate(platform);

        referenceProvider = new ReferenceProviderImpl(platform);
        elementTypeRegistry = new ElementTypeRegistryImpl(this);
        propertyTypeRegistry = new PropertyTypeRegistryImpl();
        entityElementProviderRegistry = new EntityElementProviderRegistryImpl();

        DefaultPropertyTypes.registerAll(propertyTypeRegistry, valueFormatters);

        ArmorStandElementType armorStandElementType = new ArmorStandElementType(this);
        elementTypeRegistry.register(armorStandElementType);
        entityElementProviderRegistry.register(new SimpleEntityElementProvider<>(this, armorStandElementType));

        MannequinElementType mannequinElementType = new MannequinElementType(this);
        elementTypeRegistry.register(mannequinElementType);
        entityElementProviderRegistry.register(new SimpleEntityElementProvider<>(this, mannequinElementType));

        DisplayElementType<PlatformItemDisplay> itemDisplayType = new DisplayElementType<>(this, platform.getEntityType(EntityTypeKeys.ITEM_DISPLAY), PlatformItemDisplay.class);
        elementTypeRegistry.register(itemDisplayType);
        entityElementProviderRegistry.register(new SimpleEntityElementProvider<>(this, itemDisplayType));

        DisplayElementType<PlatformBlockDisplay> blockDisplayType = new DisplayElementType<>(this, platform.getEntityType(EntityTypeKeys.BLOCK_DISPLAY), PlatformBlockDisplay.class);
        elementTypeRegistry.register(blockDisplayType);
        entityElementProviderRegistry.register(new SimpleEntityElementProvider<>(this, blockDisplayType));

        DisplayElementType<PlatformTextDisplay> textDisplayType = new TextDisplayElementType(this);
        elementTypeRegistry.register(textDisplayType);
        entityElementProviderRegistry.register(new SimpleEntityElementProvider<>(this, textDisplayType));

        InteractionElementType interactionType = new InteractionElementType(this);
        elementTypeRegistry.register(interactionType);
        entityElementProviderRegistry.register(new SimpleEntityElementProvider<>(this, interactionType));

        for (PlatformEntityType entityType : platform.getEntityTypes()) {
            if (elementTypeRegistry.getOrNull(entityType.key()) != null) {
                continue;
            }
            DefaultEntityElementType<PlatformEntity> type = new DefaultEntityElementType<>(this, entityType, PlatformEntity.class);
            elementTypeRegistry.register(type);
            entityElementProviderRegistry.register(new DefaultEntityElementProvider<>(this, type));
        }

        loadConfig();
        messageManager = new MessageManager();
        messageManager.load(config);

        sessionManager = new SessionManagerImpl(eventDispatcher(), sessionToolProvider(), this);
        elementAccessChecker = new ElementAccessChecker(eventDispatcher(), propertyTypeRegistry);
        historyManager = new HistoryManager(referenceProvider(), elementAccessChecker, eventDispatcher(), propertyTypeRegistry);
        clipboardManager = new ClipboardManager(this);
        propertyContainerFactory = new PropertyContainerFactoryImpl(this);
        entityElementResolver = new EntityElementResolverImpl(particleProviderFactory(), entityElementProviderRegistry);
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
                configNode = node;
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

    public History getHistory(PlatformPlayer player) {
        return historyManager.getHistory(player);
    }

    public Clipboard getClipboard(PlatformPlayer player) {
        return clipboardManager.getClipboard(player);
    }

    public HistoryManager historyManager() {
        return historyManager;
    }

    public ConfigurationNode getConfigurationNode() {
        return configNode;
    }

    public EasConfig getConfiguration() {
        return config;
    }

    public void openSpawnMenu(PlatformPlayer player) {
        MenuButtonCollector collector = new MenuButtonCollector();
        new EntityElementPopulator(platform()).populateSpawnMenu(this, collector, player);
        eventDispatcher().dispatchSpawnMenuOpen(player, collector);
        Menu menu = MenuLayout.createSimple(this).createMenu(Component.translatable("easyarmorstands.menu.spawn.title"), player.locale(), collector.getButtons());
        player.openInventory(menu.getInventory());
    }

    public abstract Menu createColorPicker(PlatformPlayer player, Property<ItemStack> property);

    public abstract boolean isColorPickerSupported(ItemStack item);

    @Override
    public ValueFormattersImpl valueFormatters() {
        return valueFormatters;
    }

    @Override
    public MenuManagerImpl menuManager() {
        return menuManager;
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
    public PropertyContainerFactory propertyContainerFactory() {
        return Objects.requireNonNull(propertyContainerFactory);
    }

    public ElementAccessChecker elementAccessChecker() {
        return Objects.requireNonNull(elementAccessChecker);
    }

    public ActionFactory actionFactory() {
        return historyManager().getActionFactory();
    }

    @Override
    public EntityElementResolver entityElementResolver() {
        return Objects.requireNonNull(entityElementResolver);
    }

    @Override
    public ToolFactory toolFactory() {
        return toolFactory;
    }

    @Override
    public ElementTypeRegistry elementTypeRegistry() {
        return elementTypeRegistry;
    }

    @Override
    public PropertyTypeRegistryImpl propertyTypeRegistry() {
        return Objects.requireNonNull(propertyTypeRegistry);
    }

    public ReferenceProvider referenceProvider() {
        return referenceProvider;
    }

    public DialogBuilder createDialogBuilder(PlatformPlayer player) {
        return new DialogBuilder(platform.getDialogFactory(), player.locale(),
                () -> historyManager().commit(player, null),
                reason -> player.sendMessage(Message.error(reason)));
    }

    @SuppressWarnings("PatternValidation")
    public abstract PlatformItemStack createEntitySpawnEgg(PlatformEntity entity);

    public abstract boolean isIgnored(PlatformEntity entity);

    public void update() {
        if (sessionManager != null) {
            sessionManager.update();
        }
    }

    public boolean handleClick(PlatformPlayer player, ClickContext.Type type, @Nullable PlatformEntity entity, @Nullable Block block) {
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

    public void handleSwitchSlot(PlatformPlayer player) {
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
