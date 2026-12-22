package me.m56738.easyarmorstands.paper.api.region;

import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

record RegionCheckResultImpl(boolean allowed, @Nullable Component reason) implements RegionCheckResult {
    static final RegionCheckResult ALLOW = new RegionCheckResultImpl(true, null);
    static final RegionCheckResult DENY = new RegionCheckResultImpl(false, null);

    @Override
    public boolean isAllowed() {
        return allowed;
    }

    @Override
    public @Nullable Component getReason() {
        return reason;
    }
}
