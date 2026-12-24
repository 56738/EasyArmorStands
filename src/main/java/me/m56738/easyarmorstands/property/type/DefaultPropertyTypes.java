package me.m56738.easyarmorstands.property.type;

import me.m56738.easyarmorstands.api.ArmorStandPart;
import me.m56738.easyarmorstands.api.ArmorStandSize;
import me.m56738.easyarmorstands.api.SkinPart;
import me.m56738.easyarmorstands.api.formatter.ValueFormatters;
import me.m56738.easyarmorstands.api.property.type.ArmorStandPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.BlockDisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.InteractionPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.ItemDisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.ItemFramePropertyTypes;
import me.m56738.easyarmorstands.api.property.type.MannequinPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeRegistry;
import me.m56738.easyarmorstands.api.property.type.TextDisplayPropertyTypes;
import me.m56738.easyarmorstands.permission.PermissionPredicate;
import me.m56738.easyarmorstands.permission.PropertyPermissions;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.block.BlockData;
import me.m56738.easyarmorstands.platform.api.color.ARGBColor;
import me.m56738.easyarmorstands.platform.api.color.RGBColor;
import me.m56738.easyarmorstands.platform.api.entity.Display;
import me.m56738.easyarmorstands.platform.api.entity.ItemDisplay;
import me.m56738.easyarmorstands.platform.api.entity.Pose;
import me.m56738.easyarmorstands.platform.api.entity.TextDisplay;
import me.m56738.easyarmorstands.platform.api.inventory.EquipmentSlot;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.api.profile.Profile;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.api.util.MainHand;
import me.m56738.easyarmorstands.platform.api.util.Rotations;
import me.m56738.easyarmorstands.platform.api.world.World;
import me.m56738.easyarmorstands.util.EasFormat;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.joml.Quaternionfc;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.joml.Vector3fc;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.translatable;

/**
 * Registers the definitions of the built-in property types.
 * The methods are grouped like the classes declaring the property types.
 */
public final class DefaultPropertyTypes {
    private DefaultPropertyTypes() {
    }

    public static void registerAll(PropertyTypeRegistry registry, ValueFormatters formatters) {
        registerEntity(registry, formatters);
        registerArmorStand(registry, formatters);
        registerDisplay(registry, formatters);
        registerBlockDisplay(registry, formatters);
        registerItemDisplay(registry, formatters);
        registerTextDisplay(registry, formatters);
        registerInteraction(registry, formatters);
        registerItemFrame(registry, formatters);
        registerMannequin(registry, formatters);
    }

    private static void registerEntity(PropertyTypeRegistry registry, ValueFormatters f) {
        registry.register(EntityPropertyTypes.AI, PropertyTypeDefinition.<Boolean>builder()
                .name(translatable("easyarmorstands.property.ai.name"))
                .formatter(f.toggle())
                .canChange(PermissionPredicate.of(PropertyPermissions.AI))
                .build());
        registry.register(EntityPropertyTypes.CUSTOM_NAME, PropertyTypeDefinition.<Optional<Component>>builder()
                .name(translatable("easyarmorstands.property.custom-name.name"))
                .formatter(f.optional(f.component()))
                .canChange(PermissionPredicate.of(PropertyPermissions.NAME))
                .build());
        registry.register(EntityPropertyTypes.CUSTOM_NAME_VISIBLE, PropertyTypeDefinition.<Boolean>builder()
                .name(translatable("easyarmorstands.property.custom-name-visible.name"))
                .formatter(f.visibility())
                .canChange(PermissionPredicate.of(PropertyPermissions.NAME_VISIBLE))
                .build());
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            String name = slot.name().toLowerCase(Locale.ROOT);
            registry.register(EntityPropertyTypes.EQUIPMENT.get(slot), PropertyTypeDefinition.<ItemStack>builder()
                    .name(translatable("easyarmorstands.property.equipment." + name.replace("_", "-") + ".name"))
                    .formatter(f.itemStack())
                    .canChange(PermissionPredicate.of(PropertyPermissions.equipment(slot)))
                    .copyCreativeOnly(true)
                    .build());
        }
        registry.register(EntityPropertyTypes.GLOWING, PropertyTypeDefinition.<Boolean>builder()
                .name(translatable("easyarmorstands.property.glow.name"))
                .formatter(f.toggle())
                .canChange(PermissionPredicate.of(PropertyPermissions.GLOW))
                .build());
        registry.register(EntityPropertyTypes.LOCATION, PropertyTypeDefinition.<Location>builder()
                .name(translatable("easyarmorstands.property.location.name"))
                .formatter(f.location())
                .canChange(PermissionPredicate.of(PropertyPermissions.LOCATION))
                .copyable(false)
                .build());
        registry.register(EntityPropertyTypes.WORLD, PropertyTypeDefinition.<World>builder()
                .name(translatable("easyarmorstands.property.world.name"))
                .formatter(value -> text(PlatformTypes.internal(value).key().asString()))
                .canChange(PermissionPredicate.of(PropertyPermissions.LOCATION))
                .copyable(false)
                .build());
        registry.register(EntityPropertyTypes.POSITION, PropertyTypeDefinition.<Vector3dc>builder()
                .name(translatable("easyarmorstands.property.position.name"))
                .formatter(EasFormat::formatPosition)
                .canChange(PermissionPredicate.of(PropertyPermissions.LOCATION))
                .copyable(false)
                .build());
        registry.register(EntityPropertyTypes.POSITION_X, PropertyTypeDefinition.<Double>builder()
                .name(text("X"))
                .formatter(EasFormat::formatCoordinate)
                .canChange(PermissionPredicate.of(PropertyPermissions.LOCATION))
                .copyable(false)
                .build());
        registry.register(EntityPropertyTypes.POSITION_Y, PropertyTypeDefinition.<Double>builder()
                .name(text("Y"))
                .formatter(EasFormat::formatCoordinate)
                .canChange(PermissionPredicate.of(PropertyPermissions.LOCATION))
                .copyable(false)
                .build());
        registry.register(EntityPropertyTypes.POSITION_Z, PropertyTypeDefinition.<Double>builder()
                .name(text("Z"))
                .formatter(EasFormat::formatCoordinate)
                .canChange(PermissionPredicate.of(PropertyPermissions.LOCATION))
                .copyable(false)
                .build());
        registry.register(EntityPropertyTypes.YAW, PropertyTypeDefinition.<Float>builder()
                .name(translatable("easyarmorstands.property.yaw.name"))
                .formatter(EasFormat::formatDegrees)
                .canChange(PermissionPredicate.of(PropertyPermissions.LOCATION))
                .copyable(false)
                .build());
        registry.register(EntityPropertyTypes.PITCH, PropertyTypeDefinition.<Float>builder()
                .name(translatable("easyarmorstands.property.pitch.name"))
                .formatter(EasFormat::formatDegrees)
                .canChange(PermissionPredicate.of(PropertyPermissions.LOCATION))
                .copyable(false)
                .build());
        registry.registerChild(EntityPropertyTypes.LOCATION, EntityPropertyTypes.WORLD, Location::world, Location::withWorld);
        registry.registerChild(EntityPropertyTypes.LOCATION, EntityPropertyTypes.POSITION, Location::position, Location::withPosition);
        registry.registerChild(EntityPropertyTypes.LOCATION, EntityPropertyTypes.YAW, Location::yaw, Location::withYaw);
        registry.registerChild(EntityPropertyTypes.LOCATION, EntityPropertyTypes.PITCH, Location::pitch, Location::withPitch);
        registry.registerChild(EntityPropertyTypes.POSITION, EntityPropertyTypes.POSITION_X, Vector3dc::x, (position, x) -> new Vector3d(x, position.y(), position.z()));
        registry.registerChild(EntityPropertyTypes.POSITION, EntityPropertyTypes.POSITION_Y, Vector3dc::y, (position, y) -> new Vector3d(position.x(), y, position.z()));
        registry.registerChild(EntityPropertyTypes.POSITION, EntityPropertyTypes.POSITION_Z, Vector3dc::z, (position, z) -> new Vector3d(position.x(), position.y(), z));
        registry.register(EntityPropertyTypes.SCALE, PropertyTypeDefinition.<Double>builder()
                .name(translatable("easyarmorstands.property.scale.name"))
                .formatter(f.number("0.0###"))
                .canChange(PermissionPredicate.of(PropertyPermissions.SCALE))
                .build());
        registry.register(EntityPropertyTypes.SILENT, PropertyTypeDefinition.<Boolean>builder()
                .name(translatable("easyarmorstands.property.silent.name"))
                .formatter(f.toggle())
                .canChange(PermissionPredicate.of(PropertyPermissions.SILENT))
                .build());
        registry.register(EntityPropertyTypes.TAGS, PropertyTypeDefinition.<Set<String>>builder()
                .name(translatable("easyarmorstands.property.tags.name"))
                .formatter(value -> {
                    if (value.size() > 8) {
                        return translatable("easyarmorstands.property.tags.multiple", text(value.size())).decorate(TextDecoration.ITALIC);
                    } else if (value.isEmpty()) {
                        return translatable("easyarmorstands.property.tags.none").decorate(TextDecoration.ITALIC);
                    } else {
                        return text(String.join(", ", value));
                    }
                })
                .canChange(PermissionPredicate.of(PropertyPermissions.TAGS))
                .build());
        registry.register(EntityPropertyTypes.VISIBLE, PropertyTypeDefinition.<Boolean>builder()
                .name(translatable("easyarmorstands.property.visibility.name"))
                .formatter(f.visibility())
                .canChange(PermissionPredicate.of(PropertyPermissions.VISIBLE))
                .build());
    }

    private static void registerArmorStand(PropertyTypeRegistry registry, ValueFormatters f) {
        registry.register(ArmorStandPropertyTypes.ARMS, PropertyTypeDefinition.<Boolean>builder()
                .name(translatable("easyarmorstands.property.armor-stand.arms.name"))
                .formatter(f.visibility())
                .canChange(PermissionPredicate.of(PropertyPermissions.ARMOR_STAND_ARMS))
                .build());
        registry.register(ArmorStandPropertyTypes.BASE_PLATE, PropertyTypeDefinition.<Boolean>builder()
                .name(translatable("easyarmorstands.property.armor-stand.base-plate.name"))
                .formatter(f.visibility())
                .canChange(PermissionPredicate.of(PropertyPermissions.ARMOR_STAND_BASE_PLATE))
                .build());
        registry.register(ArmorStandPropertyTypes.CAN_TICK, PropertyTypeDefinition.<Boolean>builder()
                .name(translatable("easyarmorstands.property.armor-stand.can-tick.name"))
                .formatter(f.toggle())
                .canChange(PermissionPredicate.of(PropertyPermissions.ARMOR_STAND_CAN_TICK))
                .build());
        registry.register(ArmorStandPropertyTypes.GRAVITY, PropertyTypeDefinition.<Boolean>builder()
                .name(translatable("easyarmorstands.property.gravity.name"))
                .formatter(f.toggle())
                .canChange(PermissionPredicate.of(PropertyPermissions.GRAVITY))
                .build());
        registry.register(ArmorStandPropertyTypes.INVULNERABLE, PropertyTypeDefinition.<Boolean>builder()
                .name(translatable("easyarmorstands.property.invulnerability.name"))
                .formatter(f.bool(
                        translatable("easyarmorstands.property.invulnerability.enabled"),
                        translatable("easyarmorstands.property.invulnerability.disabled")))
                .canChange(PermissionPredicate.of(PropertyPermissions.INVULNERABLE))
                .build());
        registry.register(ArmorStandPropertyTypes.LOCK, PropertyTypeDefinition.<Boolean>builder()
                .name(translatable("easyarmorstands.property.armor-stand.lock.name"))
                .formatter(f.bool(
                        translatable("easyarmorstands.property.armor-stand.lock.enabled"),
                        translatable("easyarmorstands.property.armor-stand.lock.disabled")))
                .canChange(PermissionPredicate.of(PropertyPermissions.ARMOR_STAND_LOCK))
                .build());
        registry.register(ArmorStandPropertyTypes.MARKER, PropertyTypeDefinition.<Boolean>builder()
                .name(translatable("easyarmorstands.property.armor-stand.marker.name"))
                .formatter(f.toggle())
                .canChange(PermissionPredicate.of(PropertyPermissions.ARMOR_STAND_MARKER))
                .build());
        for (ArmorStandPart part : ArmorStandPart.values()) {
            registry.register(ArmorStandPropertyTypes.POSE.get(part), PropertyTypeDefinition.<Rotations>builder()
                    .name(translatable("easyarmorstands.property.armor-stand.pose.name", part.getDisplayName()))
                    .formatter(f.rotations())
                    .canChange(PermissionPredicate.of(PropertyPermissions.armorStandPose(part)))
                    .build());
        }
        registry.register(ArmorStandPropertyTypes.SIZE, PropertyTypeDefinition.<ArmorStandSize>builder()
                .name(translatable("easyarmorstands.property.armor-stand.size.name"))
                .formatter(ArmorStandSize::getDisplayName)
                .canChange(PermissionPredicate.of(PropertyPermissions.ARMOR_STAND_SIZE))
                .build());
    }

    private static void registerDisplay(PropertyTypeRegistry registry, ValueFormatters f) {
        registry.register(DisplayPropertyTypes.BILLBOARD, PropertyTypeDefinition.<Display.Billboard>builder()
                .name(translatable("easyarmorstands.property.display.billboard.name"))
                .formatter(value -> switch (value) {
                    case FIXED -> translatable("easyarmorstands.property.display.billboard.fixed");
                    case VERTICAL -> translatable("easyarmorstands.property.display.billboard.vertical");
                    case HORIZONTAL -> translatable("easyarmorstands.property.display.billboard.horizontal");
                    case CENTER -> translatable("easyarmorstands.property.display.billboard.center");
                })
                .canChange(PermissionPredicate.of(PropertyPermissions.DISPLAY_BILLBOARD))
                .build());
        registry.register(DisplayPropertyTypes.BOX_HEIGHT, PropertyTypeDefinition.<Float>builder()
                .name(translatable("easyarmorstands.property.display.box.height.name"))
                .formatter(f.number("0.0"))
                .canChange(PermissionPredicate.of(PropertyPermissions.DISPLAY_SIZE))
                .build());
        registry.register(DisplayPropertyTypes.BOX_WIDTH, PropertyTypeDefinition.<Float>builder()
                .name(translatable("easyarmorstands.property.display.box.width.name"))
                .formatter(f.number("0.0"))
                .canChange(PermissionPredicate.of(PropertyPermissions.DISPLAY_SIZE))
                .build());
        registry.register(DisplayPropertyTypes.BRIGHTNESS, PropertyTypeDefinition.<Optional<Display.Brightness>>builder()
                .name(translatable("easyarmorstands.property.display.brightness.name"))
                .formatter(f.optional(
                        brightness -> text()
                                .append(translatable("easyarmorstands.property.display.brightness.sky", NamedTextColor.GOLD, text(brightness.skyLight())))
                                .append(text(", "))
                                .append(translatable("easyarmorstands.property.display.brightness.block", NamedTextColor.YELLOW, text(brightness.blockLight())))
                                .build(),
                        translatable("easyarmorstands.property.display.brightness.default", NamedTextColor.GRAY, TextDecoration.ITALIC)))
                .canChange(PermissionPredicate.of(PropertyPermissions.DISPLAY_BRIGHTNESS))
                .build());
        registry.register(DisplayPropertyTypes.LEFT_ROTATION, PropertyTypeDefinition.<Quaternionfc>builder()
                .name(translatable("easyarmorstands.property.display.rotation.name"))
                .formatter(f.quaternion())
                .canChange(PermissionPredicate.of(PropertyPermissions.DISPLAY_ROTATION))
                .build());
        registry.register(DisplayPropertyTypes.RIGHT_ROTATION, PropertyTypeDefinition.<Quaternionfc>builder()
                .name(translatable("easyarmorstands.property.display.shearing.name"))
                .formatter(f.quaternion())
                .canChange(PermissionPredicate.of(PropertyPermissions.DISPLAY_SHEARING))
                .build());
        registry.register(DisplayPropertyTypes.SCALE, PropertyTypeDefinition.<Vector3fc>builder()
                .name(translatable("easyarmorstands.property.display.scale.name"))
                .formatter(f.vector())
                .canChange(PermissionPredicate.of(PropertyPermissions.DISPLAY_SCALE))
                .build());
        registry.register(DisplayPropertyTypes.TRANSLATION, PropertyTypeDefinition.<Vector3fc>builder()
                .name(translatable("easyarmorstands.property.display.translation.name"))
                .formatter(f.vector())
                .canChange(PermissionPredicate.of(PropertyPermissions.DISPLAY_TRANSLATION))
                .build());
        registry.register(DisplayPropertyTypes.GLOW_COLOR, PropertyTypeDefinition.<Optional<RGBColor>>builder()
                .name(translatable("easyarmorstands.property.display.glow.color.name"))
                .formatter(f.optional(f.rgbColor(),
                        translatable("easyarmorstands.property.display.glow.color.default", NamedTextColor.WHITE)))
                .canChange(PermissionPredicate.of(PropertyPermissions.DISPLAY_GLOW_COLOR))
                .build());
        registry.register(DisplayPropertyTypes.VIEW_RANGE, PropertyTypeDefinition.<Float>builder()
                .name(translatable("easyarmorstands.property.display.view-range.name"))
                .formatter(f.number("0.0"))
                .canChange(PermissionPredicate.of(PropertyPermissions.DISPLAY_VIEW_RANGE))
                .build());
        registry.register(DisplayPropertyTypes.INTERPOLATION_DURATION, PropertyTypeDefinition.<Integer>builder()
                .name(translatable("easyarmorstands.property.display.interpolation-duration.name"))
                .formatter(f.string())
                .canChange(PermissionPredicate.of(PropertyPermissions.DISPLAY_INTERPOLATION_DURATION))
                .build());
        registry.register(DisplayPropertyTypes.TELEPORT_DURATION, PropertyTypeDefinition.<Integer>builder()
                .name(translatable("easyarmorstands.property.display.teleport-duration.name"))
                .formatter(f.string())
                .canChange(PermissionPredicate.of(PropertyPermissions.DISPLAY_TELEPORT_DURATION))
                .build());
    }

    private static void registerBlockDisplay(PropertyTypeRegistry registry, ValueFormatters f) {
        registry.register(BlockDisplayPropertyTypes.BLOCK, PropertyTypeDefinition.<BlockData>builder()
                .name(translatable("easyarmorstands.property.block-display.block.name"))
                .formatter(f.blockData())
                .canChange(PermissionPredicate.of(PropertyPermissions.DISPLAY_BLOCK))
                .build());
    }

    private static void registerItemDisplay(PropertyTypeRegistry registry, ValueFormatters f) {
        registry.register(ItemDisplayPropertyTypes.ITEM, PropertyTypeDefinition.<ItemStack>builder()
                .name(translatable("easyarmorstands.property.item.name"))
                .formatter(f.itemStack())
                .canChange(PermissionPredicate.of(PropertyPermissions.DISPLAY_ITEM))
                .copyCreativeOnly(true)
                .build());
        registry.register(ItemDisplayPropertyTypes.TRANSFORM, PropertyTypeDefinition.<ItemDisplay.ItemDisplayTransform>builder()
                .name(translatable("easyarmorstands.property.item-display.transform.name"))
                .formatter(value -> translatable("easyarmorstands.property.item-display.transform." + value.name().toLowerCase(Locale.ROOT).replace("_", "-")))
                .canChange(PermissionPredicate.of(PropertyPermissions.DISPLAY_ITEM_TRANSFORM))
                .build());
    }

    private static void registerTextDisplay(PropertyTypeRegistry registry, ValueFormatters f) {
        registry.register(TextDisplayPropertyTypes.ALIGNMENT, PropertyTypeDefinition.<TextDisplay.TextAlignment>builder()
                .name(translatable("easyarmorstands.property.text-display.alignment.name"))
                .formatter(value -> translatable("easyarmorstands.property.text-display.alignment." + value.name().toLowerCase(Locale.ROOT)))
                .canChange(PermissionPredicate.of(PropertyPermissions.DISPLAY_TEXT_ALIGNMENT))
                .build());
        registry.register(TextDisplayPropertyTypes.BACKGROUND, PropertyTypeDefinition.<Optional<ARGBColor>>builder()
                .name(translatable("easyarmorstands.property.text-display.background.name"))
                .formatter(f.optional(
                        f.argbColor(translatable("easyarmorstands.property.text-display.background.none")),
                        translatable("easyarmorstands.property.text-display.background.default", NamedTextColor.DARK_GRAY)))
                .canChange(PermissionPredicate.of(PropertyPermissions.DISPLAY_TEXT_BACKGROUND))
                .build());
        registry.register(TextDisplayPropertyTypes.LINE_WIDTH, PropertyTypeDefinition.<Integer>builder()
                .name(translatable("easyarmorstands.property.text-display.line-width.name"))
                .formatter(f.string())
                .canChange(PermissionPredicate.of(PropertyPermissions.DISPLAY_TEXT_LINE_WIDTH))
                .build());
        registry.register(TextDisplayPropertyTypes.SEE_THROUGH, PropertyTypeDefinition.<Boolean>builder()
                .name(translatable("easyarmorstands.property.text-display.see-through.name"))
                .formatter(f.toggle())
                .canChange(PermissionPredicate.of(PropertyPermissions.DISPLAY_TEXT_SEE_THROUGH))
                .build());
        registry.register(TextDisplayPropertyTypes.SHADOW, PropertyTypeDefinition.<Boolean>builder()
                .name(translatable("easyarmorstands.property.text-display.shadow.name"))
                .formatter(f.toggle())
                .canChange(PermissionPredicate.of(PropertyPermissions.DISPLAY_TEXT_SHADOW))
                .build());
        registry.register(TextDisplayPropertyTypes.TEXT, PropertyTypeDefinition.<Component>builder()
                .name(translatable("easyarmorstands.property.text-display.text.name"))
                .formatter(f.component())
                .canChange(PermissionPredicate.of(PropertyPermissions.DISPLAY_TEXT))
                .build());
    }

    private static void registerInteraction(PropertyTypeRegistry registry, ValueFormatters f) {
        registry.register(InteractionPropertyTypes.RESPONSIVE, PropertyTypeDefinition.<Boolean>builder()
                .name(translatable("easyarmorstands.property.interaction.responsive.name"))
                .formatter(f.toggle())
                .canChange(PermissionPredicate.of(PropertyPermissions.INTERACTION_RESPONSIVE))
                .build());
    }

    private static void registerItemFrame(PropertyTypeRegistry registry, ValueFormatters f) {
        registry.register(ItemFramePropertyTypes.ITEM, PropertyTypeDefinition.<ItemStack>builder()
                .name(translatable("easyarmorstands.property.item.name"))
                .formatter(f.itemStack())
                .canChange(PermissionPredicate.of(PropertyPermissions.ITEM_FRAME_ITEM))
                .copyCreativeOnly(true)
                .build());
        registry.register(ItemFramePropertyTypes.FIXED, PropertyTypeDefinition.<Boolean>builder()
                .name(translatable("easyarmorstands.property.item-frame.fixed.name"))
                .formatter(f.toggle())
                .canChange(PermissionPredicate.of(PropertyPermissions.ITEM_FRAME_FIXED))
                .build());
    }

    private static void registerMannequin(PropertyTypeRegistry registry, ValueFormatters f) {
        registry.register(MannequinPropertyTypes.MAIN_HAND, PropertyTypeDefinition.<MainHand>builder()
                .name(translatable("easyarmorstands.property.mannequin.main-hand.name"))
                .formatter(value -> switch (value) {
                    case LEFT -> translatable("easyarmorstands.property.common.hand.left");
                    case RIGHT -> translatable("easyarmorstands.property.common.hand.right");
                })
                .canChange(PermissionPredicate.of(PropertyPermissions.MANNEQUIN_MAIN_HAND))
                .build());
        registry.register(MannequinPropertyTypes.PROFILE, PropertyTypeDefinition.<Profile>builder()
                .name(translatable("easyarmorstands.property.mannequin.profile.name"))
                .formatter(f.profile())
                .canChange(PermissionPredicate.of(PropertyPermissions.MANNEQUIN_PROFILE))
                .build());
        registry.register(MannequinPropertyTypes.IMMOVABLE, PropertyTypeDefinition.<Boolean>builder()
                .name(translatable("easyarmorstands.property.mannequin.immovable.name"))
                .formatter(f.bool(
                        translatable("easyarmorstands.property.mannequin.immovable.enabled"),
                        translatable("easyarmorstands.property.mannequin.immovable.disabled")))
                .canChange(PermissionPredicate.of(PropertyPermissions.MANNEQUIN_IMMOVABLE))
                .build());
        registry.register(MannequinPropertyTypes.DESCRIPTION, PropertyTypeDefinition.<Optional<Component>>builder()
                .name(translatable("easyarmorstands.property.mannequin.description.name"))
                .formatter(f.optional(f.component()))
                .canChange(PermissionPredicate.of(PropertyPermissions.MANNEQUIN_DESCRIPTION))
                .build());
        registry.register(MannequinPropertyTypes.POSE, PropertyTypeDefinition.<Pose>builder()
                .name(translatable("easyarmorstands.property.mannequin.pose.name"))
                .formatter(f.pose())
                .canChange(PermissionPredicate.of(PropertyPermissions.MANNEQUIN_POSE))
                .build());
        for (SkinPart part : SkinPart.values()) {
            registry.register(MannequinPropertyTypes.SKIN_PART_VISIBLE.get(part), PropertyTypeDefinition.<Boolean>builder()
                    .name(translatable("easyarmorstands.property.mannequin.part.visible.name",
                            translatable("easyarmorstands.mannequin.part." + part.name().toLowerCase(Locale.ROOT).replace("_", "-"))))
                    .formatter(f.visibility())
                    .canChange(PermissionPredicate.of(PropertyPermissions.mannequinPartVisible(part)))
                    .build());
        }
    }
}
