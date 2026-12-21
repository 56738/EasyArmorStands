package me.m56738.easyarmorstands.addon.paper.api;

import me.m56738.easyarmorstands.addon.api.Addon;
import me.m56738.easyarmorstands.paper.api.region.RegionPrivilegeChecker;
import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Registers a {@link RegionPrivilegeChecker} while enabled.
 */
public class RegionAddon implements Addon {
    private final PaperAddonContext context;
    private final Supplier<RegionPrivilegeChecker> checkerFactory;
    private @Nullable RegionPrivilegeChecker checker;

    public RegionAddon(PaperAddonContext context, Supplier<RegionPrivilegeChecker> checkerFactory) {
        this.context = context;
        this.checkerFactory = checkerFactory;
    }

    @Override
    public void enable() {
        checker = checkerFactory.get();
        context.eas().getRegionPrivilegeManager().registerPrivilegeChecker(context.plugin(), checker);
    }

    @Override
    public void disable() {
        if (checker != null) {
            context.eas().getRegionPrivilegeManager().unregisterPrivilegeChecker(checker);
            checker = null;
        }
    }
}
