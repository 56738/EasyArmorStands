package me.m56738.easyarmorstands.neoforge;


import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.EasyArmorStands;
import me.m56738.easyarmorstands.message.TranslationManager;
import me.m56738.easyarmorstands.modded.EasyArmorStandsModdedImpl;
import me.m56738.easyarmorstands.modded.protocol.EditorHudPayload;
import me.m56738.easyarmorstands.neoforge.api.EasyArmorStandsNeoForgeHolder;
import me.m56738.easyarmorstands.neoforge.config.NeoForgeConfig;
import me.m56738.easyarmorstands.neoforge.permission.NeoForgePermissionRegistrar;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.modded.command.ModdedCommandAdapter;
import me.m56738.easyarmorstands.platform.modded.command.ModdedCommandRegistrar;
import me.m56738.easyarmorstands.platform.neoforge.NeoForgePlatform;
import me.m56738.easyarmorstands.platform.reference.Holder;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.server.permission.events.PermissionGatherEvent;

@Mod(EasyArmorStandsMod.MOD_ID)
public class EasyArmorStandsMod {
    public static final ComponentLogger LOGGER = ComponentLogger.logger("EasyArmorStands");
    public static final String MOD_ID = EasyArmorStands.NAMESPACE;
    private final Holder<EasyArmorStandsCommon> holder = new Holder<>();
    private final NeoForgePlatform platform;
    private final ModContainer modContainer;

    public EasyArmorStandsMod(IEventBus modBus, ModContainer modContainer) {
        this.modContainer = modContainer;

        modContainer.registerConfig(ModConfig.Type.LOCAL, NeoForgeConfig.SPEC, "easyarmorstands.toml");
        modBus.addListener(ModConfigEvent.Reloading.class, this::onConfigReloading);
        modBus.addListener(RegisterPayloadHandlersEvent.class, this::onRegisterPayloadHandlers);

        this.platform = new NeoForgePlatform(LOGGER, modBus);
        NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, this::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(ServerAboutToStartEvent.class, this::onServerAboutToStart);
        NeoForge.EVENT_BUS.addListener(PermissionGatherEvent.Nodes.class, this::onPermissionGatherNodes);
        NeoForge.EVENT_BUS.addListener(ServerStartingEvent.class, this::onServerStarting);
        NeoForge.EVENT_BUS.addListener(ServerStoppingEvent.class, this::onServerStopping);
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, this::onServerTickPost);
    }

    private void onRegisterPayloadHandlers(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
                .optional()
                .playToClient(EditorHudPayload.TYPE, EditorHudPayload.STREAM_CODEC);
    }

    private void onConfigReloading(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() != NeoForgeConfig.SPEC) {
            return;
        }
        if (holder.isValid()) {
            EasyArmorStandsCommon eas = holder.get();
            platform.getServer().execute(eas::reload);
        }
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        EasyArmorStandsCommon.registerCommands(
                new ModdedCommandRegistrar(event.getDispatcher()),
                new ModdedCommandAdapter(platform, event.getBuildContext()),
                holder,
                (_, _) -> {
                });
    }

    private void onServerAboutToStart(ServerAboutToStartEvent event) {
        MinecraftServer server = event.getServer();
        platform.initialize(server);

        TranslationManager translationManager = new TranslationManager();
        translationManager.load(null, EasyArmorStandsModdedImpl.LOGGER);

        EasyArmorStandsNeoForgeImpl eas = new EasyArmorStandsNeoForgeImpl(translationManager, platform, modContainer);
        holder.set(eas);
        EasyArmorStandsNeoForgeHolder.setInstance(eas);
        eas.onLoad();
    }

    private void onPermissionGatherNodes(PermissionGatherEvent.Nodes nodes) {
        Permissions.registerAll(platform, new NeoForgePermissionRegistrar(platform.getPermissionManager()));
        nodes.addNodes(platform.getPermissionManager().getAllNodes());
    }

    private void onServerStarting(ServerStartingEvent event) {
    }

    private void onServerStopping(ServerStoppingEvent event) {
        EasyArmorStandsNeoForgeImpl instance = (EasyArmorStandsNeoForgeImpl) EasyArmorStandsNeoForgeHolder.getInstance();
        if (instance != null) {
            instance.onDisable();
        }
        holder.clear();
    }

    private void onServerTickPost(ServerTickEvent.Post event) {
        if (holder.isValid()) {
            holder.get().update();
        }
    }

    public static boolean isTool(DataComponentGetter item) {
        EasyArmorStandsModdedImpl eas = (EasyArmorStandsModdedImpl) EasyArmorStandsNeoForgeHolder.getInstance();
        if (eas == null) {
            return false;
        }
        return eas.isTool(item);
    }
}
