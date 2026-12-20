package me.m56738.easyarmorstands.platform.entity;

import me.m56738.easyarmorstands.platform.api.entity.Pose;
import me.m56738.easyarmorstands.platform.api.profile.Profile;
import me.m56738.easyarmorstands.platform.api.util.MainHand;
import me.m56738.easyarmorstands.platform.entity.PlatformLivingEntity;
import me.m56738.easyarmorstands.platform.profile.PlatformProfile;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

public interface PlatformMannequin extends PlatformLivingEntity {
    MainHand getMainHand();

    void setMainHand(MainHand mainHand);

    PlatformProfile getProfile();

    void setProfile(Profile profile);

    boolean isImmovable();

    void setImmovable(boolean immovable);

    @Nullable Component getDescription();

    void setDescription(@Nullable Component description);

    PlatformPose getPose();

    void setPose(Pose pose);

    boolean isCapeVisible();

    void setCapeVisible(boolean visible);

    boolean isJacketVisible();

    void setJacketVisible(boolean visible);

    boolean isLeftSleeveVisible();

    void setLeftSleeveVisible(boolean visible);

    boolean isRightSleeveVisible();

    void setRightSleeveVisible(boolean visible);

    boolean isLeftPantsVisible();

    void setLeftPantsVisible(boolean visible);

    boolean isRightPantsVisible();

    void setRightPantsVisible(boolean visible);

    boolean isHatVisible();

    void setHatVisible(boolean visible);
}
