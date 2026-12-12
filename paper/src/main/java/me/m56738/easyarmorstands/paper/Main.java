package me.m56738.easyarmorstands.paper;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.command.sender.EasCommandSender;
import me.m56738.easyarmorstands.message.TranslationManager;
import me.m56738.easyarmorstands.paper.api.EasyArmorStandsPaperHolder;
import me.m56738.easyarmorstands.paper.command.ComponentSuggestionMapper;
import me.m56738.easyarmorstands.paper.listener.PaperToolListener;
import me.m56738.easyarmorstands.paper.listener.PaperVisibilityListener;
import me.m56738.easyarmorstands.paper.permission.PaperPermissionRegistrar;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.paper.PaperPlatform;
import me.m56738.easyarmorstands.platform.reference.Holder;
import org.bstats.bukkit.Metrics;
import org.bukkit.plugin.java.JavaPlugin;
import org.incendo.cloud.paper.PaperCommandManager;
import org.jspecify.annotations.Nullable;

public class Main extends JavaPlugin {
    private final Holder<EasyArmorStandsCommon> holder;
    private final MainThreadExecutor executor;
    private final TranslationManager translationManager;
    private final PaperCommandManager.Bootstrapped<EasCommandSender> commandManager;
    private final PaperPlatform platform;
    private final PaperPermissionRegistrar permissionRegistrar = new PaperPermissionRegistrar(getServer());
    private @Nullable EasyArmorStandsPaperImpl eas;

    public Main(Holder<EasyArmorStandsCommon> holder, MainThreadExecutor executor, TranslationManager translationManager, PaperCommandManager.Bootstrapped<EasCommandSender> commandManager) {
        this.holder = holder;
        this.executor = executor;
        this.translationManager = translationManager;
        this.commandManager = commandManager;
        this.platform = new PaperPlatform(getServer());
        executor.setPlugin(this);
    }

    @Override
    public void onLoad() {
        platform.initialize(this);

        eas = new EasyArmorStandsPaperImpl(this, translationManager, platform, commandManager);
        holder.set(eas);
        EasyArmorStandsPaperHolder.initialize(eas);

        eas.onLoad();

        Permissions.registerAll(platform, holder.get().propertyTypeRegistry(), permissionRegistrar);
    }

    @Override
    public void onEnable() {
        if (eas == null) {
            return;
        }

        platform.enable();

        commandManager.onEnable();
        commandManager.appendSuggestionMapper(new ComponentSuggestionMapper());

        new Metrics(this, 17911);

        eas.onEnable();

        getServer().getPluginManager().registerEvents(new PaperToolListener(eas), this);
        getServer().getPluginManager().registerEvents(new PaperVisibilityListener(eas), this);
        getServer().getScheduler().runTaskTimer(this, eas::update, 0, 1);
    }

    @Override
    public void onDisable() {
        if (eas != null) {
            eas.onDisable();
        }

        permissionRegistrar.unregisterAll();
    }
}
