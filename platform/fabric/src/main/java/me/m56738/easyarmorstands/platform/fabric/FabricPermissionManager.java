package me.m56738.easyarmorstands.platform.fabric;

import me.m56738.easyarmorstands.platform.modded.PermissionHierarchy;
import net.fabricmc.fabric.api.permission.v1.PermissionContextOwner;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.PermissionLevel;

import java.util.Collection;

public class FabricPermissionManager {
    private final PermissionHierarchy hierarchy = new PermissionHierarchy();

    public void register(String permission, Collection<String> children) {
        hierarchy.register(permission, children);
    }

    public boolean hasPermission(PermissionContextOwner owner, String permission) {
        TriState value = owner.checkPermission(getIdentifier(permission));
        if (value != TriState.DEFAULT) {
            return value == TriState.TRUE;
        }
        return owner.getPermissionContext().permissionLevel().isEqualOrHigherThan(PermissionLevel.GAMEMASTERS)
                || hierarchy.isIncluded(permission, parent -> hasPermission(owner, parent));
    }

    private static Identifier getIdentifier(String permission) {
        int i = permission.indexOf('.');
        return Identifier.fromNamespaceAndPath(permission.substring(0, i), permission.substring(i + 1).replace('.', '/'));
    }
}
