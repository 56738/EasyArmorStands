package me.m56738.easyarmorstands.addon.lands;

import me.angeschossen.lands.api.LandsIntegration;
import me.angeschossen.lands.api.flags.enums.FlagTarget;
import me.angeschossen.lands.api.flags.enums.RoleFlagCategory;
import me.angeschossen.lands.api.flags.type.Flags;
import me.angeschossen.lands.api.flags.type.RoleFlag;
import me.angeschossen.lands.api.role.Role;
import me.m56738.easyarmorstands.addon.api.Addon;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.lib.configurate.ConfigurationNode;
import me.m56738.easyarmorstands.lib.configurate.serialize.SerializationException;
import me.m56738.easyarmorstands.paper.api.EasyArmorStandsPaper;
import me.m56738.easyarmorstands.paper.api.region.RegionPrivilegeChecker;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.Nullable;

public class LandsAddon implements Addon {
    private static final String FLAG_NAME = "easyarmorstands_edit";

    private final PaperAddonContext context;
    private final Plugin plugin;
    private final EasyArmorStandsPaper eas;
    private final LandsIntegration integration;

    private @Nullable RegionPrivilegeChecker privilegeChecker;
    private @Nullable RoleFlag flag;

    public LandsAddon(PaperAddonContext context) {
        this.context = context;
        this.plugin = context.plugin();
        this.eas = context.eas();
        this.integration = LandsIntegration.of(plugin);
        integration.onLoad(this::onLoad);
        context.registerPermissions(LandsPermissions.class);
    }

    private static boolean hasSimilarFlag(@Nullable Role role) {
        return role != null && role.hasFlag(Flags.BLOCK_PLACE);
    }

    private void onLoad() {
        flag = RoleFlag.of(integration, FlagTarget.PLAYER, RoleFlagCategory.ACTION, FLAG_NAME);
        configureFlag(flag);
    }

    private void configureFlag(RoleFlag flag) {
        ConfigurationNode config = context.config().node("flag");
        try {
            ItemStack icon = config.node("icon").get(ItemStack.class);
            if (icon != null) {
                flag.setIcon(eas.getAdapter().toNative(icon));
            }
        } catch (SerializationException e) {
            plugin.getSLF4JLogger().error("Failed to load Lands flag icon", e);
        }
        flag.setDisplayName(config.node("display-name").getString(""));
        flag.setDescription(config.node("description").getString(""));
        flag.setDisplay(config.node("display").getBoolean());
        flag.setUpdatePredicate(LandsAddon::hasSimilarFlag);
    }

    @Override
    public void enable() {
        if (flag == null) {
            throw new IllegalStateException("Lands flag was not registered");
        }
        privilegeChecker = new LandsPrivilegeChecker(integration, flag);
        eas.getRegionPrivilegeCheckerRegistry().register(plugin, privilegeChecker);
    }

    @Override
    public void disable() {
        if (privilegeChecker != null) {
            eas.getRegionPrivilegeCheckerRegistry().unregister(privilegeChecker);
            privilegeChecker = null;
        }
    }

    @Override
    public void reload() {
        if (flag != null) {
            configureFlag(flag);
        }
    }
}
