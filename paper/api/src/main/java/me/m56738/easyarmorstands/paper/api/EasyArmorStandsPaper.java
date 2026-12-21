package me.m56738.easyarmorstands.paper.api;

import me.m56738.easyarmorstands.api.EasyArmorStands;
import me.m56738.easyarmorstands.paper.api.region.RegionPrivilegeCheckerRegistry;
import me.m56738.easyarmorstands.platform.paper.api.PaperPlatformAdapter;

public interface EasyArmorStandsPaper extends EasyArmorStands {
    static EasyArmorStandsPaper getInstance() {
        EasyArmorStandsPaper instance = EasyArmorStandsPaperHolder.getInstance();
        if (instance == null) {
            throw new IllegalStateException("EasyArmorStands is not initialized");
        }
        return instance;
    }

    RegionPrivilegeCheckerRegistry getRegionPrivilegeCheckerRegistry();

    PaperPlatformAdapter getAdapter();
}
