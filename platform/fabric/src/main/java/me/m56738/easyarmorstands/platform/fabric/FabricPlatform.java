package me.m56738.easyarmorstands.platform.fabric;

import me.m56738.easyarmorstands.platform.modded.ModdedPlatform;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.function.Predicate;

public class FabricPlatform extends ModdedPlatform {
    private final FabricPermissionManager permissionManager = new FabricPermissionManager();

    public FabricPlatform(ComponentLogger logger) {
        super(logger);
        new FabricPlatformListener(this);
    }

    public FabricPermissionManager getPermissionManager() {
        return permissionManager;
    }

    @Override
    public String getName() {
        return FabricLoader.getInstance().getModContainer("fabricloader")
                .map(ModContainer::getMetadata)
                .map(ModMetadata::getName)
                .orElse("Fabric");
    }

    @Override
    public String getVersion() {
        return FabricLoader.getInstance().getModContainer("fabricloader")
                .map(ModContainer::getMetadata)
                .map(ModMetadata::getVersion)
                .map(Version::getFriendlyString)
                .orElse("Unknown");
    }

    @Override
    public boolean hasPermission(ServerPlayer player, String permission) {
        return permissionManager.hasPermission(player, permission);
    }

    @Override
    public boolean hasPermission(CommandSourceStack stack, String permission) {
        return permissionManager.hasPermission(stack, permission);
    }

    @Override
    public Predicate<CommandSourceStack> createPermissionRequirement(Collection<String> permissions, boolean restricted) {
        return PermissionPredicates.custom(context -> permissions.stream()
                .anyMatch(permission -> permissionManager.hasPermission(context, permission)), !restricted);
    }
}
