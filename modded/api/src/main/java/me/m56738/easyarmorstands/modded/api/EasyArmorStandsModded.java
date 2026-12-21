package me.m56738.easyarmorstands.modded.api;

import me.m56738.easyarmorstands.api.EasyArmorStands;
import me.m56738.easyarmorstands.platform.modded.api.ModdedNativeAdapter;
import org.jetbrains.annotations.Contract;

public interface EasyArmorStandsModded extends EasyArmorStands {
    @Contract(pure = true)
    ModdedNativeAdapter getAdapter();
}
