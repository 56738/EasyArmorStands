package me.m56738.easyarmorstands.platform.neoforge;

import me.m56738.easyarmorstands.platform.modded.PermissionHierarchy;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionSetSupplier;
import net.neoforged.neoforge.server.permission.PermissionAPI;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;
import net.neoforged.neoforge.server.permission.nodes.PermissionTypes;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class NeoForgePermissionManager {
    private final Map<String, PermissionNode<Boolean>> nodes = new HashMap<>();
    private final PermissionHierarchy hierarchy = new PermissionHierarchy();

    public void register(String permission, Collection<String> children) {
        int i = permission.indexOf('.');
        nodes.put(permission, new PermissionNode<>(
                permission.substring(0, i), permission.substring(i + 1), PermissionTypes.BOOLEAN,
                (target, _, _) -> target != null && resolveDefault(target, permission)));
        hierarchy.register(permission, children);
    }

    private boolean resolveDefault(PermissionSetSupplier target, String permission) {
        return target.permissions().hasPermission(new Permission.HasCommandLevel(PermissionLevel.GAMEMASTERS))
                || hierarchy.isIncluded(permission, parent -> PermissionAPI.getPermission(target, get(parent)));
    }

    public PermissionNode<Boolean> get(String name) {
        PermissionNode<Boolean> node = nodes.get(name);
        if (node == null) {
            throw new IllegalArgumentException("Permission not registered: " + name);
        }
        return node;
    }

    public Collection<PermissionNode<?>> getAllNodes() {
        return Collections.unmodifiableCollection(nodes.values());
    }
}
