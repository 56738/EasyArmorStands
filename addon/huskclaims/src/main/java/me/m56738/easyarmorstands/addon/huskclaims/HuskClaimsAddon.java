package me.m56738.easyarmorstands.addon.huskclaims;

import me.m56738.easyarmorstands.addon.api.Addon;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.api.EasyArmorStands;
import me.m56738.easyarmorstands.paper.api.EasyArmorStandsPaper;
import net.kyori.adventure.key.Key;
import net.william278.huskclaims.api.BukkitHuskClaimsAPI;
import net.william278.huskclaims.libraries.cloplib.operation.OperationType;
import net.william278.huskclaims.libraries.cloplib.operation.OperationTypeRegistry;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.Nullable;

public class HuskClaimsAddon implements Addon {
    private static final Key EDIT = EasyArmorStands.key("edit");
    private final Plugin plugin;
    private final EasyArmorStandsPaper eas;
    private @Nullable OperationTypeRegistry operationTypeRegistry;
    private @Nullable HuskClaimsPrivilegeChecker privilegeChecker;

    public HuskClaimsAddon(PaperAddonContext context) {
        this.plugin = context.plugin();
        this.eas = context.eas();
        context.registerPermissions(HuskClaimsPermissions.class);
    }

    @Override
    public void enable() {
        BukkitHuskClaimsAPI api = BukkitHuskClaimsAPI.getInstance();
        OperationTypeRegistry registry = api.getOperationTypeRegistry();
        OperationType operationType = registry.createOperationType(EDIT, true);
        registry.registerOperationType(operationType);
        operationTypeRegistry = registry;

        privilegeChecker = new HuskClaimsPrivilegeChecker(api, operationType);
        eas.getRegionPrivilegeCheckerRegistry().register(plugin, privilegeChecker);
    }

    @Override
    public void disable() {
        if (privilegeChecker != null) {
            eas.getRegionPrivilegeCheckerRegistry().unregister(privilegeChecker);
            privilegeChecker = null;
        }

        if (operationTypeRegistry != null) {
            operationTypeRegistry.unregisterOperationType(EDIT);
            operationTypeRegistry = null;
        }
    }
}
