package me.m56738.easyarmorstands.platform.modded;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Remembers which permissions include other permissions, because the permission APIs of the mod loaders don't.
 */
public class PermissionHierarchy {
    private final Map<String, Set<String>> parents = new HashMap<>();

    public void register(String permission, Collection<String> children) {
        for (String child : children) {
            parents.computeIfAbsent(child, _ -> new LinkedHashSet<>()).add(permission);
        }
    }

    /**
     * Checks whether a permission which directly includes the specified permission is granted.
     */
    public boolean isIncluded(String permission, Predicate<String> isGranted) {
        return parents.getOrDefault(permission, Set.of()).stream().anyMatch(isGranted);
    }
}
