package me.m56738.easyarmorstands.paper.api;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

@ApiStatus.Internal
public final class EasyArmorStandsPaperHolder {
    private static @Nullable EasyArmorStandsPaper instance;

    private EasyArmorStandsPaperHolder() {
    }

    public static @Nullable EasyArmorStandsPaper getInstance() {
        return instance;
    }

    public static void setInstance(@Nullable EasyArmorStandsPaper instance) {
        EasyArmorStandsPaperHolder.instance = instance;
    }
}
