package me.m56738.easyarmorstands.platform.command;

import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.permission.PermissionChecker;
import net.kyori.adventure.util.TriState;
import org.jspecify.annotations.Nullable;

public interface CommandSource extends Audience {
    @Nullable PlatformPlayer executorPlayer();

    default boolean hasPermission(String permission) {
        PermissionChecker checker = getOrDefault(PermissionChecker.POINTER, PermissionChecker.always(TriState.FALSE));
        return checker.test(permission);
    }
}
