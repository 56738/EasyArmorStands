package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.ArmorStandPart;
import me.m56738.easyarmorstands.api.ArmorStandSize;
import me.m56738.easyarmorstands.api.SkinPart;
import me.m56738.easyarmorstands.api.element.ConfigurableEntityElement;
import me.m56738.easyarmorstands.api.element.ElementTypeRegistry;
import me.m56738.easyarmorstands.api.menu.MenuBuilder;
import me.m56738.easyarmorstands.api.menu.button.MenuIcon;
import me.m56738.easyarmorstands.api.property.PropertyRegistry;
import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.api.property.type.ArmorStandPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.BlockDisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.InteractionPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.ItemDisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.ItemFramePropertyTypes;
import me.m56738.easyarmorstands.api.property.type.MannequinPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.TextDisplayPropertyTypes;
import me.m56738.easyarmorstands.menu.button.SpawnButton;
import me.m56738.easyarmorstands.platform.Platform;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.inventory.EquipmentSlot;
import me.m56738.easyarmorstands.platform.entity.PlatformArmorStand;
import me.m56738.easyarmorstands.platform.entity.PlatformBlockDisplay;
import me.m56738.easyarmorstands.platform.entity.PlatformDisplay;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformInteraction;
import me.m56738.easyarmorstands.platform.entity.PlatformItemDisplay;
import me.m56738.easyarmorstands.platform.entity.PlatformItemFrame;
import me.m56738.easyarmorstands.platform.entity.PlatformLivingEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformMannequin;
import me.m56738.easyarmorstands.platform.entity.PlatformMob;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.entity.PlatformTextDisplay;
import me.m56738.easyarmorstands.property.armorstand.ArmorStandLockAccessor;
import me.m56738.easyarmorstands.property.armorstand.ArmorStandPoseAccessor;
import me.m56738.easyarmorstands.property.display.DisplayLeftRotationAccessor;
import me.m56738.easyarmorstands.property.display.DisplayRightRotationAccessor;
import me.m56738.easyarmorstands.property.display.DisplayScaleAccessor;
import me.m56738.easyarmorstands.property.display.DisplayTranslationAccessor;
import me.m56738.easyarmorstands.property.display.text.TextDisplayBackgroundAccessor;
import me.m56738.easyarmorstands.property.entity.EntityComponentAccessor;
import me.m56738.easyarmorstands.property.entity.EntityEquipmentAccessor;
import me.m56738.easyarmorstands.property.entity.EntityLocationAccessor;
import me.m56738.easyarmorstands.property.entity.EntityOptionalComponentAccessor;
import me.m56738.easyarmorstands.property.entity.EntityScaleAccessor;
import me.m56738.easyarmorstands.property.entity.EntityTagsAccessor;
import me.m56738.easyarmorstands.registry.EntityTypeKeys;
import me.m56738.easyarmorstands.registry.ItemTypeKeys;

import java.util.EnumSet;
import java.util.Objects;

public class EntityElementPopulator {
    private final Platform platform;

    private static final EnumSet<EquipmentSlot> DEFAULT_SLOTS = EnumSet.of(
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET,
            EquipmentSlot.HAND,
            EquipmentSlot.OFF_HAND);

    public EntityElementPopulator(Platform platform) {
        this.platform = platform;
    }

    public void populateSpawnMenu(EasyArmorStandsCommon eas, MenuBuilder builder, PlatformPlayer player) {
        ElementTypeRegistry elementTypeRegistry = eas.getElementTypeRegistry();
        builder.addButton(new SpawnButton(eas, player, elementTypeRegistry.get(EntityTypeKeys.ARMOR_STAND), MenuIcon.of(Objects.requireNonNull(platform.getItemType(ItemTypeKeys.ARMOR_STAND)).createItemStack())));
        builder.addButton(new SpawnButton(eas, player, elementTypeRegistry.get(EntityTypeKeys.ITEM_DISPLAY), MenuIcon.of(Objects.requireNonNull(platform.getItemType(ItemTypeKeys.STICK)).createItemStack())));
        builder.addButton(new SpawnButton(eas, player, elementTypeRegistry.get(EntityTypeKeys.BLOCK_DISPLAY), MenuIcon.of(Objects.requireNonNull(platform.getItemType(ItemTypeKeys.STONE)).createItemStack())));
        builder.addButton(new SpawnButton(eas, player, elementTypeRegistry.get(EntityTypeKeys.TEXT_DISPLAY), MenuIcon.of(Objects.requireNonNull(platform.getItemType(ItemTypeKeys.NAME_TAG)).createItemStack())));
        builder.addButton(new SpawnButton(eas, player, elementTypeRegistry.get(EntityTypeKeys.INTERACTION), MenuIcon.of(Objects.requireNonNull(platform.getItemType(ItemTypeKeys.TARGET)).createItemStack())));
        builder.addButton(new SpawnButton(eas, player, elementTypeRegistry.get(EntityTypeKeys.MANNEQUIN), MenuIcon.of(Objects.requireNonNull(platform.getItemType(ItemTypeKeys.PLAYER_HEAD)).createItemStack())));
    }

    public void registerProperties(ConfigurableEntityElement<?> element) {
        PlatformEntity entity = PlatformTypes.internal(element.getEntity());
        PropertyRegistry registry = element.getProperties();
        registerEntityProperties(entity, registry);
        if (entity instanceof PlatformLivingEntity) {
            registerLivingEntityProperties((PlatformLivingEntity) entity, registry);
        }
        if (entity instanceof PlatformMob) {
            registerMobProperties((PlatformMob) entity, registry);
        }
        if (entity instanceof PlatformArmorStand) {
            registerArmorStandProperties((PlatformArmorStand) entity, registry);
        }
        if (entity instanceof PlatformMannequin) {
            registerMannequinProperties((PlatformMannequin) entity, registry);
        }
        if (entity instanceof PlatformDisplay) {
            registerDisplayProperties((PlatformDisplay) entity, registry);
        }
        if (entity instanceof PlatformItemDisplay) {
            registerItemDisplayProperties((PlatformItemDisplay) entity, registry);
        }
        if (entity instanceof PlatformBlockDisplay) {
            registerBlockDisplayProperties((PlatformBlockDisplay) entity, registry);
        }
        if (entity instanceof PlatformTextDisplay) {
            registerTextDisplayProperties((PlatformTextDisplay) entity, registry);
        }
        if (entity instanceof PlatformInteraction) {
            registerInteractionProperties((PlatformInteraction) entity, registry);
        }
        if (entity instanceof PlatformItemFrame itemFrame) {
            registerItemFrameProperties(itemFrame, registry);
        }
    }

    private void registerEntityProperties(PlatformEntity entity, PropertyRegistry registry) {
        registry.register(EntityPropertyTypes.GLOWING, ValueAccessor.of(entity::isGlowing, entity::setGlowing));
        registry.register(EntityPropertyTypes.LOCATION, new EntityLocationAccessor(entity));
        registry.register(EntityPropertyTypes.SILENT, ValueAccessor.of(entity::isSilent, entity::setSilent));
        registry.register(EntityPropertyTypes.TAGS, new EntityTagsAccessor(entity));
        registry.register(EntityPropertyTypes.CUSTOM_NAME, new EntityOptionalComponentAccessor(EntityPropertyTypes.CUSTOM_NAME, entity, entity::getCustomName, entity::setCustomName));
        registry.register(EntityPropertyTypes.CUSTOM_NAME_VISIBLE, ValueAccessor.of(entity::isCustomNameVisible, entity::setCustomNameVisible));
    }

    private void registerLivingEntityProperties(PlatformLivingEntity entity, PropertyRegistry registry) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (hasSlot(entity, slot)) {
                registry.register(EntityPropertyTypes.EQUIPMENT.get(slot), new EntityEquipmentAccessor(entity, slot));
            }
        }
        registry.register(EntityPropertyTypes.SCALE, new EntityScaleAccessor(entity));
    }

    private void registerMobProperties(PlatformMob entity, PropertyRegistry registry) {
        registry.register(EntityPropertyTypes.AI, ValueAccessor.of(entity::hasAI, entity::setAI));
    }

    private boolean hasSlot(PlatformLivingEntity entity, EquipmentSlot slot) {
        if (EntityTypeKeys.ARMOR_STAND.equals(entity.type().key())) {
            return DEFAULT_SLOTS.contains(slot);
        }
        return entity.hasEquipmentSlot(slot);
    }

    private void registerArmorStandProperties(PlatformArmorStand entity, PropertyRegistry registry) {
        registry.register(ArmorStandPropertyTypes.ARMS, ValueAccessor.of(entity::hasArms, entity::setArms));
        registry.register(ArmorStandPropertyTypes.BASE_PLATE, ValueAccessor.of(entity::hasBasePlate, entity::setBasePlate));
        registry.register(ArmorStandPropertyTypes.MARKER, ValueAccessor.of(entity::isMarker, entity::setMarker));
        registry.register(ArmorStandPropertyTypes.SIZE, ValueAccessor.of(
                () -> ArmorStandSize.get(entity.isSmall()),
                size -> entity.setSmall(size.isSmall())));
        registry.register(EntityPropertyTypes.VISIBLE, ValueAccessor.of(entity::isVisible, entity::setVisible));
        if (entity.isCanTickSupported()) {
            registry.register(ArmorStandPropertyTypes.CAN_TICK, ValueAccessor.of(entity::canTick, entity::setCanTick));
        }
        registry.register(ArmorStandPropertyTypes.GRAVITY, ValueAccessor.of(entity::hasGravity, entity::setGravity));
        registry.register(ArmorStandPropertyTypes.INVULNERABLE, ValueAccessor.of(entity::isInvulnerable, entity::setInvulnerable));
        registry.register(ArmorStandPropertyTypes.LOCK, new ArmorStandLockAccessor(entity));
        for (ArmorStandPart part : ArmorStandPart.values()) {
            registry.register(ArmorStandPropertyTypes.POSE.get(part), new ArmorStandPoseAccessor(entity, part));
        }
    }

    private void registerMannequinProperties(PlatformMannequin entity, PropertyRegistry registry) {
        registry.register(MannequinPropertyTypes.MAIN_HAND, ValueAccessor.of(entity::getMainHand, entity::setMainHand));
        registry.register(MannequinPropertyTypes.PROFILE, ValueAccessor.of(entity::getProfile, entity::setProfile));
        registry.register(MannequinPropertyTypes.IMMOVABLE, ValueAccessor.of(entity::isImmovable, entity::setImmovable));
        registry.register(MannequinPropertyTypes.DESCRIPTION, new EntityOptionalComponentAccessor(MannequinPropertyTypes.DESCRIPTION, entity, entity::getDescription, entity::setDescription));
        registry.register(MannequinPropertyTypes.POSE, ValueAccessor.of(entity::getPose, entity::setPose));
        registry.register(MannequinPropertyTypes.SKIN_PART_VISIBLE.get(SkinPart.CAPE), ValueAccessor.of(entity::isCapeVisible, entity::setCapeVisible));
        registry.register(MannequinPropertyTypes.SKIN_PART_VISIBLE.get(SkinPart.JACKET), ValueAccessor.of(entity::isJacketVisible, entity::setJacketVisible));
        registry.register(MannequinPropertyTypes.SKIN_PART_VISIBLE.get(SkinPart.LEFT_SLEEVE), ValueAccessor.of(entity::isLeftSleeveVisible, entity::setLeftSleeveVisible));
        registry.register(MannequinPropertyTypes.SKIN_PART_VISIBLE.get(SkinPart.RIGHT_SLEEVE), ValueAccessor.of(entity::isRightSleeveVisible, entity::setRightSleeveVisible));
        registry.register(MannequinPropertyTypes.SKIN_PART_VISIBLE.get(SkinPart.LEFT_PANTS), ValueAccessor.of(entity::isLeftPantsVisible, entity::setLeftPantsVisible));
        registry.register(MannequinPropertyTypes.SKIN_PART_VISIBLE.get(SkinPart.RIGHT_PANTS), ValueAccessor.of(entity::isRightPantsVisible, entity::setRightPantsVisible));
        registry.register(MannequinPropertyTypes.SKIN_PART_VISIBLE.get(SkinPart.HAT), ValueAccessor.of(entity::isHatVisible, entity::setHatVisible));
    }

    private void registerDisplayProperties(PlatformDisplay entity, PropertyRegistry registry) {
        registry.register(DisplayPropertyTypes.TRANSLATION, new DisplayTranslationAccessor(entity));
        registry.register(DisplayPropertyTypes.LEFT_ROTATION, new DisplayLeftRotationAccessor(entity));
        registry.register(DisplayPropertyTypes.SCALE, new DisplayScaleAccessor(entity));
        registry.register(DisplayPropertyTypes.RIGHT_ROTATION, new DisplayRightRotationAccessor(entity));
        registry.register(DisplayPropertyTypes.BILLBOARD, ValueAccessor.of(entity::getBillboard, entity::setBillboard));
        registry.register(DisplayPropertyTypes.BRIGHTNESS, ValueAccessor.ofNullable(entity::getBrightness, entity::setBrightness));
        registry.register(DisplayPropertyTypes.BOX_WIDTH, ValueAccessor.of(entity::getDisplayWidth, entity::setDisplayWidth));
        registry.register(DisplayPropertyTypes.BOX_HEIGHT, ValueAccessor.of(entity::getDisplayHeight, entity::setDisplayHeight));
        registry.register(DisplayPropertyTypes.GLOW_COLOR, ValueAccessor.ofNullable(entity::getGlowColorOverride, entity::setGlowColorOverride));
        registry.register(DisplayPropertyTypes.VIEW_RANGE, ValueAccessor.of(entity::getViewRange, entity::setViewRange));
        registry.register(DisplayPropertyTypes.INTERPOLATION_DURATION, ValueAccessor.of(entity::getInterpolationDuration, entity::setInterpolationDuration));
        registry.register(DisplayPropertyTypes.TELEPORT_DURATION, ValueAccessor.of(entity::getTeleportDuration, entity::setTeleportDuration));
    }

    private void registerItemDisplayProperties(PlatformItemDisplay entity, PropertyRegistry registry) {
        registry.register(ItemDisplayPropertyTypes.ITEM, ValueAccessor.of(entity::getItemStack, entity::setItemStack));
        registry.register(ItemDisplayPropertyTypes.TRANSFORM, ValueAccessor.of(entity::getItemDisplayTransform, entity::setItemDisplayTransform));
    }

    private void registerBlockDisplayProperties(PlatformBlockDisplay entity, PropertyRegistry registry) {
        registry.register(BlockDisplayPropertyTypes.BLOCK, ValueAccessor.of(entity::getBlock, entity::setBlock));
    }

    private void registerTextDisplayProperties(PlatformTextDisplay entity, PropertyRegistry registry) {
        registry.register(TextDisplayPropertyTypes.ALIGNMENT, ValueAccessor.of(entity::getAlignment, entity::setAlignment));
        registry.register(TextDisplayPropertyTypes.BACKGROUND, new TextDisplayBackgroundAccessor(entity));
        registry.register(TextDisplayPropertyTypes.LINE_WIDTH, ValueAccessor.of(entity::getLineWidth, entity::setLineWidth));
        registry.register(TextDisplayPropertyTypes.SEE_THROUGH, ValueAccessor.of(entity::isSeeThrough, entity::setSeeThrough));
        registry.register(TextDisplayPropertyTypes.SHADOW, ValueAccessor.of(entity::isShadowed, entity::setShadowed));
        registry.register(TextDisplayPropertyTypes.TEXT, new EntityComponentAccessor(TextDisplayPropertyTypes.TEXT, entity, entity::getText, entity::setText));
    }

    private void registerInteractionProperties(PlatformInteraction entity, PropertyRegistry registry) {
        registry.register(DisplayPropertyTypes.BOX_WIDTH, ValueAccessor.of(entity::getInteractionWidth, entity::setInteractionWidth));
        registry.register(DisplayPropertyTypes.BOX_HEIGHT, ValueAccessor.of(entity::getInteractionHeight, entity::setInteractionHeight));
        registry.register(InteractionPropertyTypes.RESPONSIVE, ValueAccessor.of(entity::isResponsive, entity::setResponsive));
    }

    private void registerItemFrameProperties(PlatformItemFrame entity, PropertyRegistry registry) {
        registry.register(ItemFramePropertyTypes.ITEM, ValueAccessor.of(entity::getItem, entity::setItem));
        registry.register(ItemFramePropertyTypes.FIXED, ValueAccessor.of(entity::isFixed, entity::setFixed));
        registry.register(EntityPropertyTypes.VISIBLE, ValueAccessor.of(entity::isVisible, entity::setVisible));
    }
}
