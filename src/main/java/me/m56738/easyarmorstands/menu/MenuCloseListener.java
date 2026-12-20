package me.m56738.easyarmorstands.menu;

import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import org.jetbrains.annotations.NotNull;

public interface MenuCloseListener {
    void onClose(@NotNull PlatformPlayer player, @NotNull Menu menu);
}
