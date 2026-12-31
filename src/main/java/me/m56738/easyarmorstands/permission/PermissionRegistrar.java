package me.m56738.easyarmorstands.permission;

import org.jspecify.annotations.Nullable;

import java.util.Set;

public interface PermissionRegistrar {
    void registerPermission(String name, @Nullable String description, Set<String> children);
}
