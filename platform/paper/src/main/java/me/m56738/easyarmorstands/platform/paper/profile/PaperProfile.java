package me.m56738.easyarmorstands.platform.paper.profile;

import io.papermc.paper.datacomponent.item.ResolvableProfile;
import me.m56738.easyarmorstands.platform.api.profile.Profile;
import me.m56738.easyarmorstands.platform.profile.PlatformProfile;
import net.kyori.adventure.text.object.ObjectContents;
import net.kyori.adventure.text.object.PlayerHeadObjectContents;

@SuppressWarnings("UnstableApiUsage")
public interface PaperProfile extends PlatformProfile {
    static PaperProfile fromNative(ResolvableProfile profile) {
        return new PaperProfileImpl(profile);
    }

    ResolvableProfile getNative();

    static ResolvableProfile toNative(Profile profile) {
        return ((PaperProfile) profile).getNative();
    }

    @Override
    default PlayerHeadObjectContents asObjectContents() {
        return ObjectContents.playerHead(getNative());
    }
}
