package me.m56738.easyarmorstands.fabric;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.config.EasConfigStore;
import me.m56738.easyarmorstands.fabric.api.EasyArmorStandsFabricHolder;
import me.m56738.easyarmorstands.fabric.config.FabricConfigManager;
import me.m56738.easyarmorstands.message.TranslationManager;
import me.m56738.easyarmorstands.modded.EasyArmorStandsModdedImpl;
import me.m56738.easyarmorstands.modded.protocol.EditorHudPayload;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.fabric.FabricPlatform;
import me.m56738.easyarmorstands.platform.modded.command.ModdedCommandAdapter;
import me.m56738.easyarmorstands.platform.modded.command.ModdedCommandRegistrar;
import me.m56738.easyarmorstands.platform.reference.Holder;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.core.component.DataComponentGetter;

public class EasyArmorStandsMod implements ModInitializer {
    private final Holder<EasyArmorStandsCommon> holder = new Holder<>();

    @Override
    public void onInitialize() {
        EasConfigStore.Holder.set(FabricConfigManager.getInstance());
        PayloadTypeRegistry.clientboundPlay().register(EditorHudPayload.TYPE, EditorHudPayload.STREAM_CODEC);
        FabricPlatform platform = new FabricPlatform(EasyArmorStandsModdedImpl.LOGGER);

        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, _) ->
                EasyArmorStandsCommon.registerCommands(
                        new ModdedCommandRegistrar(dispatcher),
                        new ModdedCommandAdapter(platform, buildContext),
                        holder,
                        (_, _) -> {
                        }));

        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            platform.initialize(server);
            Permissions.registerAll(platform, (name, _, children) -> platform.getPermissionManager().register(name, children));

            TranslationManager translationManager = new TranslationManager();
            translationManager.load(null, EasyArmorStandsModdedImpl.LOGGER);

            EasyArmorStandsFabricImpl eas = new EasyArmorStandsFabricImpl(translationManager, platform);
            holder.set(eas);
            EasyArmorStandsFabricHolder.setInstance(eas);
            FabricConfigManager.getInstance().setReloadListener(() -> server.execute(eas::reload));
            eas.onLoad();
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(_ -> {
            FabricConfigManager.getInstance().setReloadListener(null);
            EasyArmorStandsFabricImpl instance = (EasyArmorStandsFabricImpl) EasyArmorStandsFabricHolder.getInstance();
            if (instance != null) {
                instance.onDisable();
            }
            EasyArmorStandsFabricHolder.setInstance(null);
            holder.clear();
        });

        ServerTickEvents.END_SERVER_TICK.register(_ -> {
            if (holder.isValid()) {
                holder.get().update();
            }
        });
    }

    public static boolean isTool(DataComponentGetter item) {
        EasyArmorStandsModdedImpl eas = (EasyArmorStandsModdedImpl) EasyArmorStandsFabricHolder.getInstance();
        if (eas == null) {
            return false;
        }
        return eas.isTool(item);
    }
}
