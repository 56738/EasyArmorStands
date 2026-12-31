package me.m56738.easyarmorstands.permission;

import me.m56738.easyarmorstands.api.ArmorStandPart;
import me.m56738.easyarmorstands.api.SkinPart;
import me.m56738.easyarmorstands.platform.api.inventory.EquipmentSlot;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Permissions which only exist to include the permissions required for a certain type of server.
 */
public final class PermissionPacks {
    public static final String SURVIVAL = "easyarmorstands.survival";
    public static final String CREATIVE = "easyarmorstands.creative";

    private static final List<String> CREATIVE_ENTITY_TYPES = List.of(
            "blockdisplay", "interaction", "itemdisplay", "mannequin", "textdisplay");

    private PermissionPacks() {
    }

    public static void register(PermissionRegistrar registrar) {
        registrar.registerPermission(SURVIVAL,
                "Allow editing armor stands and their basic properties",
                getSurvivalPermissions());
        registrar.registerPermission(CREATIVE,
                "Allow spawning and editing armor stands, display entities and mannequins",
                getCreativePermissions());
    }

    private static Set<String> getSurvivalPermissions() {
        Set<String> permissions = new LinkedHashSet<>(List.of(
                Permissions.ALIGN,
                Permissions.CLIPBOARD,
                Permissions.EDIT + ".armorstand",
                Permissions.GIVE,
                Permissions.SELECT,
                Permissions.SNAP,
                PropertyPermissions.ARMOR_STAND_ARMS,
                PropertyPermissions.ARMOR_STAND_BASE_PLATE,
                PropertyPermissions.ARMOR_STAND_CAN_TICK,
                PropertyPermissions.ARMOR_STAND_LOCK,
                PropertyPermissions.ARMOR_STAND_SIZE,
                PropertyPermissions.GRAVITY,
                PropertyPermissions.LOCATION,
                PropertyPermissions.VISIBLE,
                PropertyPermissions.equipment(EquipmentSlot.HAND),
                PropertyPermissions.equipment(EquipmentSlot.OFF_HAND),
                PropertyPermissions.equipment(EquipmentSlot.FEET),
                PropertyPermissions.equipment(EquipmentSlot.LEGS),
                PropertyPermissions.equipment(EquipmentSlot.CHEST),
                PropertyPermissions.equipment(EquipmentSlot.HEAD),
                PropertyPermissions.equipment(EquipmentSlot.BODY)));
        for (ArmorStandPart part : ArmorStandPart.values()) {
            permissions.add(PropertyPermissions.armorStandPose(part));
        }
        return permissions;
    }

    private static Set<String> getCreativePermissions() {
        Set<String> permissions = new LinkedHashSet<>(List.of(
                SURVIVAL,
                Permissions.CLONE,
                Permissions.COLOR,
                Permissions.CONVERT,
                Permissions.COPY_ENTITY,
                Permissions.DESTROY + ".armorstand",
                Permissions.POSITION,
                Permissions.REDO,
                Permissions.SPAWN + ".armorstand",
                Permissions.UNDO,
                PropertyPermissions.AI,
                PropertyPermissions.ARMOR_STAND_MARKER,
                PropertyPermissions.DISPLAY_BILLBOARD,
                PropertyPermissions.DISPLAY_BLOCK,
                PropertyPermissions.DISPLAY_BRIGHTNESS,
                PropertyPermissions.DISPLAY_GLOW_COLOR,
                PropertyPermissions.DISPLAY_INTERPOLATION_DURATION,
                PropertyPermissions.DISPLAY_ITEM,
                PropertyPermissions.DISPLAY_ITEM_TRANSFORM,
                PropertyPermissions.DISPLAY_ROTATION,
                PropertyPermissions.DISPLAY_SCALE,
                PropertyPermissions.DISPLAY_SHEARING,
                PropertyPermissions.DISPLAY_SIZE,
                PropertyPermissions.DISPLAY_TELEPORT_DURATION,
                PropertyPermissions.DISPLAY_TEXT,
                PropertyPermissions.DISPLAY_TEXT_ALIGNMENT,
                PropertyPermissions.DISPLAY_TEXT_BACKGROUND,
                PropertyPermissions.DISPLAY_TEXT_LINE_WIDTH,
                PropertyPermissions.DISPLAY_TEXT_SEE_THROUGH,
                PropertyPermissions.DISPLAY_TEXT_SHADOW,
                PropertyPermissions.DISPLAY_TRANSLATION,
                PropertyPermissions.GLOW,
                PropertyPermissions.INTERACTION_RESPONSIVE,
                PropertyPermissions.INVULNERABLE,
                PropertyPermissions.MANNEQUIN_DESCRIPTION,
                PropertyPermissions.MANNEQUIN_IMMOVABLE,
                PropertyPermissions.MANNEQUIN_MAIN_HAND,
                PropertyPermissions.MANNEQUIN_PROFILE,
                PropertyPermissions.NAME,
                PropertyPermissions.NAME_VISIBLE,
                PropertyPermissions.SILENT));
        for (SkinPart part : SkinPart.values()) {
            permissions.add(PropertyPermissions.mannequinPartVisible(part));
        }
        for (String type : CREATIVE_ENTITY_TYPES) {
            permissions.add(Permissions.EDIT + "." + type);
            permissions.add(Permissions.SPAWN + "." + type);
            permissions.add(Permissions.DESTROY + "." + type);
        }
        return permissions;
    }
}
