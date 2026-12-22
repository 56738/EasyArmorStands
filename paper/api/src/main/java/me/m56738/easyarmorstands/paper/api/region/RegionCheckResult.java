package me.m56738.easyarmorstands.paper.api.region;

import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

/**
 * The result of {@link RegionPrivilegeChecker#check}.
 */
public interface RegionCheckResult {
    static RegionCheckResult allow() {
        return RegionCheckResultImpl.ALLOW;
    }

    /**
     * Denies the action. A generic message is shown to the player.
     */
    static RegionCheckResult deny() {
        return RegionCheckResultImpl.DENY;
    }

    /**
     * Denies the action and shows the reason to the player.
     */
    static RegionCheckResult deny(Component reason) {
        return new RegionCheckResultImpl(false, reason);
    }

    boolean isAllowed();

    @Nullable Component getReason();
}
