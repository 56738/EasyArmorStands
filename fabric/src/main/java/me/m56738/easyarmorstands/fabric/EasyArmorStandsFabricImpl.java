package me.m56738.easyarmorstands.fabric;

import me.m56738.easyarmorstands.config.EasConfig;
import me.m56738.easyarmorstands.event.EventDispatcher;
import me.m56738.easyarmorstands.fabric.api.EasyArmorStandsFabric;
import me.m56738.easyarmorstands.fabric.config.FabricConfigManager;
import me.m56738.easyarmorstands.fabric.event.FabricEventDispatcher;
import me.m56738.easyarmorstands.message.TranslationManager;
import me.m56738.easyarmorstands.modded.EasyArmorStandsModdedImpl;
import me.m56738.easyarmorstands.modded.protocol.EditorHudPayload;
import me.m56738.easyarmorstands.modded.protocol.ModdedEditorHudSender;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.modded.ModdedPlatform;
import me.m56738.easyarmorstands.protocol.EditorHudSender;
import me.m56738.gizmo.fabric.api.FabricServerGizmos;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.metadata.ModMetadata;

import java.nio.file.Path;

public class EasyArmorStandsFabricImpl extends EasyArmorStandsModdedImpl implements EasyArmorStandsFabric {
    private final FabricEventDispatcher eventDispatcher = new FabricEventDispatcher();
    private final EditorHudSender editorHudSender;

    public EasyArmorStandsFabricImpl(TranslationManager translationManager, ModdedPlatform platform) {
        super(translationManager, platform, FabricServerGizmos.create(), EasyArmorStandsFabricImpl.class.getClassLoader());
        this.editorHudSender = new ModdedEditorHudSender(
                platform,
                player -> ServerPlayNetworking.canSend(player, EditorHudPayload.TYPE),
                ServerPlayNetworking::send);
    }

    @Override
    public String getVersion() {
        return FabricLoader.getInstance().getModContainer("easyarmorstands")
                .map(ModContainer::getMetadata)
                .map(ModMetadata::getVersion)
                .map(Version::getFriendlyString)
                .orElse("Unknown");
    }

    @Override
    protected EasConfig loadConfiguration() {
        return FabricConfigManager.getInstance().load();
    }

    @Override
    public Path getConfigFolder() {
        return FabricLoader.getInstance().getConfigDir().resolve("easyarmorstands");
    }

    @Override
    public EventDispatcher eventDispatcher() {
        return eventDispatcher;
    }

    @Override
    public EditorHudSender editorHudSender() {
        return editorHudSender;
    }

    @Override
    public boolean isIgnored(PlatformEntity entity) {
        return false;
    }
}
