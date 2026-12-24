package me.m56738.easyarmorstands.permission;

import me.m56738.easyarmorstands.addon.api.Description;
import me.m56738.easyarmorstands.api.ArmorStandPart;
import me.m56738.easyarmorstands.api.SkinPart;
import me.m56738.easyarmorstands.platform.api.inventory.EquipmentSlot;

import java.util.Locale;

/**
 * Permissions for changing the built-in properties.
 */
public final class PropertyPermissions {
    @Description("Allow editing the AI of entities")
    public static final String AI = "easyarmorstands.property.ai";

    @Description("Allow editing whether entities are glowing")
    public static final String GLOW = "easyarmorstands.property.glow";

    @Description("Allow editing the gravity of armor stands")
    public static final String GRAVITY = "easyarmorstands.property.gravity";

    @Description("Allow editing the invulnerability of armor stands")
    public static final String INVULNERABLE = "easyarmorstands.property.invulnerable";

    @Description("Allow editing the location of entities")
    public static final String LOCATION = "easyarmorstands.property.location";

    @Description("Allow editing the name of entities")
    public static final String NAME = "easyarmorstands.property.name";

    @Description("Allow editing the name visibility of entities")
    public static final String NAME_VISIBLE = "easyarmorstands.property.name.visible";

    @Description("Allow editing the scale of entities")
    public static final String SCALE = "easyarmorstands.property.scale";

    @Description("Allow editing whether entities are silent")
    public static final String SILENT = "easyarmorstands.property.silent";

    @Description("Allow editing the tags of entities")
    public static final String TAGS = "easyarmorstands.property.tags";

    @Description("Allow editing the visibility of entities")
    public static final String VISIBLE = "easyarmorstands.property.visible";

    @Description("Allow editing the arm visibility of armor stands")
    public static final String ARMOR_STAND_ARMS = "easyarmorstands.property.armorstand.arms";

    @Description("Allow editing the base plate visibility of armor stands")
    public static final String ARMOR_STAND_BASE_PLATE = "easyarmorstands.property.armorstand.baseplate";

    @Description("Allow editing whether armor stands are ticked")
    public static final String ARMOR_STAND_CAN_TICK = "easyarmorstands.property.armorstand.cantick";

    @Description("Allow editing the equipment lock of armor stands")
    public static final String ARMOR_STAND_LOCK = "easyarmorstands.property.armorstand.lock";

    @Description("Allow editing whether armor stands are markers")
    public static final String ARMOR_STAND_MARKER = "easyarmorstands.property.armorstand.marker";

    @Description("Allow editing the size of armor stands")
    public static final String ARMOR_STAND_SIZE = "easyarmorstands.property.armorstand.size";

    @Description("Allow editing the billboard mode of displays")
    public static final String DISPLAY_BILLBOARD = "easyarmorstands.property.display.billboard";

    @Description("Allow editing the block of block displays")
    public static final String DISPLAY_BLOCK = "easyarmorstands.property.display.block";

    @Description("Allow editing the brightness of displays")
    public static final String DISPLAY_BRIGHTNESS = "easyarmorstands.property.display.brightness";

    @Description("Allow editing the glow color of displays")
    public static final String DISPLAY_GLOW_COLOR = "easyarmorstands.property.display.glow.color";

    @Description("Allow editing the interpolation duration of displays")
    public static final String DISPLAY_INTERPOLATION_DURATION = "easyarmorstands.property.display.interpolation.duration";

    @Description("Allow editing the item of item displays")
    public static final String DISPLAY_ITEM = "easyarmorstands.property.display.item";

    @Description("Allow editing the item transform of item displays")
    public static final String DISPLAY_ITEM_TRANSFORM = "easyarmorstands.property.display.item.transform";

    @Description("Allow editing the rotation of displays")
    public static final String DISPLAY_ROTATION = "easyarmorstands.property.display.rotation";

    @Description("Allow editing the scale of displays")
    public static final String DISPLAY_SCALE = "easyarmorstands.property.display.scale";

    @Description("Allow editing the shearing of displays")
    public static final String DISPLAY_SHEARING = "easyarmorstands.property.display.shearing";

    @Description("Allow editing the bounding box size of displays")
    public static final String DISPLAY_SIZE = "easyarmorstands.property.display.size";

    @Description("Allow editing the teleport duration of displays")
    public static final String DISPLAY_TELEPORT_DURATION = "easyarmorstands.property.display.teleport.duration";

    @Description("Allow editing the text of text displays")
    public static final String DISPLAY_TEXT = "easyarmorstands.property.display.text";

    @Description("Allow editing the text alignment of text displays")
    public static final String DISPLAY_TEXT_ALIGNMENT = "easyarmorstands.property.display.text.alignment";

    @Description("Allow editing the background color of text displays")
    public static final String DISPLAY_TEXT_BACKGROUND = "easyarmorstands.property.display.text.background";

    @Description("Allow editing the line width of text displays")
    public static final String DISPLAY_TEXT_LINE_WIDTH = "easyarmorstands.property.display.text.linewidth";

    @Description("Allow editing whether text displays are visible through blocks")
    public static final String DISPLAY_TEXT_SEE_THROUGH = "easyarmorstands.property.display.text.seethrough";

    @Description("Allow editing the text shadow of text displays")
    public static final String DISPLAY_TEXT_SHADOW = "easyarmorstands.property.display.text.shadow";

    @Description("Allow editing the translation of displays")
    public static final String DISPLAY_TRANSLATION = "easyarmorstands.property.display.translation";

    @Description("Allow editing the view range of displays")
    public static final String DISPLAY_VIEW_RANGE = "easyarmorstands.property.display.viewrange";

    @Description("Allow editing whether interaction entities are responsive")
    public static final String INTERACTION_RESPONSIVE = "easyarmorstands.property.interaction.responsive";

    @Description("Allow editing whether item frames are fixed")
    public static final String ITEM_FRAME_FIXED = "easyarmorstands.property.itemframe.fixed";

    @Description("Allow editing the item of item frames")
    public static final String ITEM_FRAME_ITEM = "easyarmorstands.property.itemframe.item";

    @Description("Allow editing the description of mannequins")
    public static final String MANNEQUIN_DESCRIPTION = "easyarmorstands.property.mannequin.description";

    @Description("Allow editing whether mannequins are immovable")
    public static final String MANNEQUIN_IMMOVABLE = "easyarmorstands.property.mannequin.immovable";

    @Description("Allow editing the main hand of mannequins")
    public static final String MANNEQUIN_MAIN_HAND = "easyarmorstands.property.mannequin.mainhand";

    @Description("Allow editing the pose of mannequins")
    public static final String MANNEQUIN_POSE = "easyarmorstands.property.mannequin.pose";

    @Description("Allow editing the profile of mannequins")
    public static final String MANNEQUIN_PROFILE = "easyarmorstands.property.mannequin.profile";

    private PropertyPermissions() {
    }

    public static String equipment(EquipmentSlot slot) {
        return "easyarmorstands.property.equipment." + slot.name().toLowerCase(Locale.ROOT).replace("_", "");
    }

    public static String armorStandPose(ArmorStandPart part) {
        return "easyarmorstands.property.armorstand.pose." + part.name().toLowerCase(Locale.ROOT).replace("_", "");
    }

    public static String mannequinPartVisible(SkinPart part) {
        return "easyarmorstands.property.mannequin.part.visible." + switch (part) {
            case CAPE -> "cape";
            case JACKET -> "jacket";
            case LEFT_SLEEVE -> "sleeve.left";
            case RIGHT_SLEEVE -> "sleeve.right";
            case LEFT_PANTS -> "pants.left";
            case RIGHT_PANTS -> "pants.right";
            case HAT -> "hat";
        };
    }
}
