package me.m56738.easyarmorstands.paper;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.color.ColorPicker;
import me.m56738.easyarmorstands.config.EasConfig;
import me.m56738.easyarmorstands.config.ItemConfig;
import me.m56738.easyarmorstands.menu.Menu;
import me.m56738.easyarmorstands.message.TranslationManager;
import me.m56738.easyarmorstands.paper.addon.AddonManager;
import me.m56738.easyarmorstands.paper.api.EasyArmorStandsPaper;
import me.m56738.easyarmorstands.paper.api.region.RegionPrivilegeCheckerRegistry;
import me.m56738.easyarmorstands.paper.color.PaperColorPickerContext;
import me.m56738.easyarmorstands.paper.config.PaperConfig;
import me.m56738.easyarmorstands.paper.config.PaperConfigLoader;
import me.m56738.easyarmorstands.paper.element.PaperEntitySpawnEggProvider;
import me.m56738.easyarmorstands.paper.event.PaperEventDispatcher;
import me.m56738.easyarmorstands.paper.permission.PaperPermissionRegistrar;
import me.m56738.easyarmorstands.paper.protocol.PaperEditorHudSender;
import me.m56738.easyarmorstands.paper.region.RegionPrivilegeCheckerRegistryImpl;
import me.m56738.easyarmorstands.paper.session.PaperSessionToolProvider;
import me.m56738.easyarmorstands.paper.shape.PaperGizmoShapeProviderFactory;
import me.m56738.easyarmorstands.paper.update.UpdateManager;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemStack;
import me.m56738.easyarmorstands.platform.paper.PaperPlatform;
import me.m56738.easyarmorstands.platform.paper.PaperPlatformAdapterImpl;
import me.m56738.easyarmorstands.platform.paper.api.PaperPlatformAdapter;
import me.m56738.easyarmorstands.platform.paper.entity.PaperEntity;
import me.m56738.easyarmorstands.platform.paper.inventory.PaperItemStack;
import me.m56738.easyarmorstands.platform.reference.Holder;
import me.m56738.easyarmorstands.platform.reference.Reference;
import me.m56738.easyarmorstands.protocol.EditorHudSender;
import me.m56738.easyarmorstands.session.SessionToolProvider;
import me.m56738.easyarmorstands.shape.ShapeProviderFactory;
import me.m56738.gizmo.paper.api.PaperGizmos;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.Plugin;

import java.nio.file.Path;

public class EasyArmorStandsPaperImpl extends EasyArmorStandsCommon implements EasyArmorStandsPaper {
    private final Plugin plugin;
    private final SessionToolProvider sessionToolProvider;
    private final RegionPrivilegeCheckerRegistryImpl regionPrivilegeCheckerRegistry;
    private final AddonManager addonManager;
    private final PaperEventDispatcher eventDispatcher;
    private final PaperEditorHudSender editorHudSender;
    private final PaperPlatformAdapter adapter = new PaperPlatformAdapterImpl();
    private final Holder<PaperGizmos> gizmos = new Holder<>();
    private final Holder<ShapeProviderFactory> shapeProviderFactory = new Holder<>();
    private final Holder<UpdateManager> updateManager = new Holder<>();
    private final PaperConfigLoader configLoader;
    private PaperConfig paperConfig = new PaperConfig();

    public EasyArmorStandsPaperImpl(Plugin plugin, TranslationManager translationManager, PaperPlatform platform, PaperPermissionRegistrar permissionRegistrar) {
        super(translationManager, platform);
        this.plugin = plugin;
        this.sessionToolProvider = new PaperSessionToolProvider(this);
        this.regionPrivilegeCheckerRegistry = new RegionPrivilegeCheckerRegistryImpl();
        this.addonManager = new AddonManager(plugin, this, permissionRegistrar, getLogger());
        this.eventDispatcher = new PaperEventDispatcher();
        this.editorHudSender = new PaperEditorHudSender(plugin);
        this.configLoader = new PaperConfigLoader(getConfigFolder(), getClassLoader(), getLogger(), getVersion());
    }

    @Override
    public String getVersion() {
        return plugin.getPluginMeta().getVersion();
    }

    @Override
    public Path getConfigFolder() {
        return plugin.getDataFolder().toPath();
    }

    @Override
    public ComponentLogger getLogger() {
        return plugin.getComponentLogger();
    }

    @Override
    public ClassLoader getClassLoader() {
        return plugin.getClass().getClassLoader();
    }

    @Override
    public PaperEventDispatcher eventDispatcher() {
        return eventDispatcher;
    }

    @Override
    public EditorHudSender editorHudSender() {
        return editorHudSender;
    }

    @Override
    public Reference<ShapeProviderFactory> shapeProviderFactory() {
        return shapeProviderFactory;
    }

    @Override
    public SessionToolProvider sessionToolProvider() {
        return sessionToolProvider;
    }

    @Override
    public RegionPrivilegeCheckerRegistry getRegionPrivilegeCheckerRegistry() {
        return regionPrivilegeCheckerRegistry;
    }

    @Override
    public PaperPlatformAdapter getAdapter() {
        return adapter;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        addonManager.load(getClassLoader());
    }

    public void onEnable() {
        editorHudSender.register();
        gizmos.set(PaperGizmos.create(plugin));
        shapeProviderFactory.set(new PaperGizmoShapeProviderFactory(gizmos.get()));
        addonManager.enable();
        try {
            loadUpdateChecker();
        } catch (Exception e) {
            getLogger().warn("Failed to initialize update checks");
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        editorHudSender.unregister();
        addonManager.disable();
        regionPrivilegeCheckerRegistry.unregisterAll();
        if (gizmos.isValid()) {
            gizmos.get().close();
            gizmos.clear();
        }
        shapeProviderFactory.clear();
        if (updateManager.isValid()) {
            updateManager.get().unregister();
            updateManager.clear();
        }
    }

    @Override
    protected EasConfig loadConfiguration() {
        paperConfig = configLoader.load();
        return paperConfig.common;
    }

    public PaperConfig getPaperConfiguration() {
        return paperConfig;
    }

    public ItemStack parseItemStack(ConfigurationSection section) {
        return configLoader.parseItem(section, new ItemConfig()).createItemStack(platform());
    }

    @Override
    public void reload() {
        super.reload();
        addonManager.reload();
        try {
            loadUpdateChecker();
        } catch (Exception e) {
            getLogger().warn("Failed to update update checker", e);
        }
    }

    @Override
    public Menu createColorPicker(PlatformPlayer player, Property<ItemStack> property) {
        return ColorPicker.create(this, player, new PaperColorPickerContext(platform(), property, getTransactionFactory(), player));
    }

    @Override
    public boolean isColorPickerSupported(ItemStack item) {
        return PaperColorPickerContext.hasColor(PaperItemStack.toNative(item).getItemMeta());
    }

    @Override
    public PlatformItemStack createEntitySpawnEgg(PlatformEntity entity) {
        return PaperItemStack.fromNative(PaperEntitySpawnEggProvider.createSpawnEgg(PaperEntity.toNative(entity)));
    }

    @Override
    public boolean isIgnored(PlatformEntity entity) {
        return PaperEntity.toNative(entity).hasMetadata("NPC");
    }

    @Override
    public boolean canDetect(PlatformEntity entity) {
        return paperConfig.allowNonPersistent || entity.isPersistent();
    }

    private void loadUpdateChecker() {
        if (paperConfig.updateCheckEnabled) {
            if (!updateManager.isValid()) {
                updateManager.set(new UpdateManager(plugin, Permissions.UPDATE_NOTIFY));
            }
        } else {
            if (updateManager.isValid()) {
                updateManager.get().unregister();
                updateManager.clear();
            }
        }
    }
}
