package me.m56738.easyarmorstands.fabric.permission;

import me.m56738.easyarmorstands.permission.PermissionPacks;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.permission.PropertyPermissions;
import me.m56738.easyarmorstands.platform.fabric.FabricPermissionManager;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.fabricmc.fabric.api.permission.v1.PermissionEvents;
import net.fabricmc.fabric.api.permission.v1.PermissionNode;
import net.minecraft.server.permissions.PermissionLevel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FabricPermissionManagerTest {
    private static final String EDIT_ARMOR_STAND = Permissions.EDIT + ".armorstand";
    private static final Map<String, Boolean> values = new HashMap<>();

    private final FabricPermissionManager manager = new FabricPermissionManager();
    private final PermissionContext player = createPlayer(PermissionLevel.ALL);
    private final PermissionContext operator = createPlayer(PermissionLevel.GAMEMASTERS);

    @BeforeAll
    static void registerPermissionHandler() {
        PermissionEvents.ON_REQUEST.register(new PermissionEvents.OnRequest() {
            @Override
            public <T> T handlePermissionRequest(PermissionContext context, PermissionNode<T> permission) {
                return permission.cast(values.get(permission.key().toString()));
            }
        });
    }

    private static PermissionContext createPlayer(PermissionLevel level) {
        return PermissionContext.create(UUID.randomUUID(), PermissionContext.Type.PLAYER, level);
    }

    @BeforeEach
    void setUp() {
        values.clear();
        Permissions.registerStatic((name, _, children) -> manager.register(name, children));
        PermissionPacks.register((name, _, children) -> manager.register(name, children));
        manager.register(EDIT_ARMOR_STAND, Set.of(Permissions.EDIT));
    }

    @Test
    void operatorsHavePermissionsByDefault() {
        assertTrue(manager.hasPermission(operator, EDIT_ARMOR_STAND));
        assertFalse(manager.hasPermission(player, EDIT_ARMOR_STAND));
    }

    @Test
    void operatorsCanBeDenied() {
        values.put("easyarmorstands:edit/armorstand", false);
        assertFalse(manager.hasPermission(operator, EDIT_ARMOR_STAND));
    }

    @Test
    void packIncludesPermissions() {
        values.put("easyarmorstands:survival", true);
        assertTrue(manager.hasPermission(player, EDIT_ARMOR_STAND));
        assertTrue(manager.hasPermission(player, Permissions.EDIT));
        assertTrue(manager.hasPermission(player, Permissions.OPEN));
        assertTrue(manager.hasPermission(player, PropertyPermissions.ARMOR_STAND_ARMS));
        assertFalse(manager.hasPermission(player, Permissions.UNDO));
        assertFalse(manager.hasPermission(player, Permissions.DEBUG));
    }

    @Test
    void packIncludesOtherPack() {
        values.put("easyarmorstands:creative", true);
        assertTrue(manager.hasPermission(player, Permissions.UNDO));
        assertTrue(manager.hasPermission(player, PropertyPermissions.ARMOR_STAND_ARMS));
    }

    @Test
    void includedPermissionCanBeDenied() {
        values.put("easyarmorstands:creative", true);
        values.put("easyarmorstands:undo", false);
        assertFalse(manager.hasPermission(player, Permissions.UNDO));
        assertTrue(manager.hasPermission(player, Permissions.REDO));
    }

    @Test
    void deniedPackDoesNotDenyPermissionsGrantedElsewhere() {
        values.put("easyarmorstands:survival", false);
        values.put("easyarmorstands:snap", true);
        assertTrue(manager.hasPermission(player, Permissions.SNAP));
        assertFalse(manager.hasPermission(player, Permissions.ALIGN));
    }
}
