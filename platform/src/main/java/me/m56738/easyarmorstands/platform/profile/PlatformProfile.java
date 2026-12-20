package me.m56738.easyarmorstands.platform.profile;

import me.m56738.easyarmorstands.platform.api.profile.Profile;
import net.kyori.adventure.text.object.ObjectContentsLike;
import net.kyori.adventure.text.object.PlayerHeadObjectContents;

public interface PlatformProfile extends Profile, ObjectContentsLike {
    @Override
    PlayerHeadObjectContents asObjectContents();
}
