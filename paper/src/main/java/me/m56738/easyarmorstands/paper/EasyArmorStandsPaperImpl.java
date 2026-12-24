package me.m56738.easyarmorstands.paper;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.color.ColorPicker;
import me.m56738.easyarmorstands.menu.Menu;
import me.m56738.easyarmorstands.message.TranslationManager;
import me.m56738.easyarmorstands.paper.addon.AddonManager;
import me.m56738.easyarmorstands.paper.api.EasyArmorStandsPaper;
import me.m56738.easyarmorstands.paper.api.region.RegionPrivilegeCheckerRegistry;
import me.m56738.easyarmorstands.paper.color.PaperColorPickerContext;
import me.m56738.easyarmorstands.paper.element.PaperEntitySpawnEggProvider;
import me.m56738.easyarmorstands.paper.event.PaperEventDispatcher;
import me.m56738.easyarmorstands.paper.permission.PaperPermissionRegistrar;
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
import me.m56738.easyarmorstands.session.SessionToolProvider;
import me.m56738.easyarmorstands.shape.ShapeProviderFactory;
import me.m56738.gizmo.bukkit.api.BukkitGizmos;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.bukkit.plugin.Plugin;

import java.nio.file.Path;

public class EasyArmorStandsPaperImpl extends EasyArmorStandsCommon implements EasyArmorStandsPaper {
    private final Plugin plugin;
    private final SessionToolProvider sessionToolProvider;
    private final RegionPrivilegeCheckerRegistryImpl regionPrivilegeCheckerRegistry;
    private final AddonManager addonManager;
    private final PaperEventDispatcher eventDispatcher;
    private final PaperPlatformAdapter adapter = new PaperPlatformAdapterImpl();
    private final Holder<BukkitGizmos> gizmos = new Holder<>();
    private final Holder<ShapeProviderFactory> shapeProviderFactory = new Holder<>();
    private final Holder<UpdateManager> updateManager = new Holder<>();

    public EasyArmorStandsPaperImpl(Plugin plugin, TranslationManager translationManager, PaperPlatform platform, PaperPermissionRegistrar permissionRegistrar) {
        super(translationManager, platform);
        this.plugin = plugin;
        this.sessionToolProvider = new PaperSessionToolProvider(this);
        this.regionPrivilegeCheckerRegistry = new RegionPrivilegeCheckerRegistryImpl();
        this.addonManager = new AddonManager(plugin, this, permissionRegistrar, getLogger());
        this.eventDispatcher = new PaperEventDispatcher();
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
        gizmos.set(BukkitGizmos.create(plugin));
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
    public void reload() {
        super.reload();
        addonManager.reload();
    }

    @Override
    public Menu createColorPicker(PlatformPlayer player, Property<ItemStack> property) {
        return ColorPicker.create(this, player, new PaperColorPickerContext(platform(), property, description -> historyManager().commit(player, description)));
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

    private void loadUpdateChecker() {
        if (getConfiguration().updateCheck.enabled) {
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
