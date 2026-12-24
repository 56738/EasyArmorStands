package me.m56738.easyarmorstands.permission;

import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.entity.Player;

import java.util.function.Predicate;

public final class PermissionPredicate implements Predicate<Player> {
    private final String permission;

    private PermissionPredicate(String permission) {
        this.permission = permission;
    }

    public static Predicate<Player> of(String permission) {
        return new PermissionPredicate(permission);
    }

    @Override
    public boolean test(Player player) {
        return PlatformTypes.internal(player).hasPermission(permission);
    }
}
