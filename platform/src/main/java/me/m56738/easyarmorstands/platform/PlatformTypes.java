package me.m56738.easyarmorstands.platform;

import me.m56738.easyarmorstands.platform.api.block.Block;
import me.m56738.easyarmorstands.platform.api.block.BlockData;
import me.m56738.easyarmorstands.platform.api.entity.ArmorStand;
import me.m56738.easyarmorstands.platform.api.entity.Display;
import me.m56738.easyarmorstands.platform.api.entity.Entity;
import me.m56738.easyarmorstands.platform.api.entity.EntityType;
import me.m56738.easyarmorstands.platform.api.entity.ItemDisplay;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import me.m56738.easyarmorstands.platform.api.entity.Pose;
import me.m56738.easyarmorstands.platform.api.entity.TextDisplay;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.api.inventory.ItemType;
import me.m56738.easyarmorstands.platform.api.profile.Profile;
import me.m56738.easyarmorstands.platform.api.world.World;
import me.m56738.easyarmorstands.platform.block.PlatformBlock;
import me.m56738.easyarmorstands.platform.block.PlatformBlockData;
import me.m56738.easyarmorstands.platform.entity.PlatformArmorStand;
import me.m56738.easyarmorstands.platform.entity.PlatformDisplay;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformEntityType;
import me.m56738.easyarmorstands.platform.entity.PlatformItemDisplay;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.entity.PlatformPose;
import me.m56738.easyarmorstands.platform.entity.PlatformTextDisplay;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemStack;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemType;
import me.m56738.easyarmorstands.platform.profile.PlatformProfile;
import me.m56738.easyarmorstands.platform.world.PlatformWorld;

/**
 * Narrows public platform types to their internal interfaces.
 * <p>
 * Every instance is created by a platform implementation, so it always implements the internal interface.
 */
public final class PlatformTypes {
    private PlatformTypes() {
    }

    public static PlatformEntity internal(Entity entity) {
        return (PlatformEntity) entity;
    }

    public static PlatformPlayer internal(Player player) {
        return (PlatformPlayer) player;
    }

    public static PlatformArmorStand internal(ArmorStand armorStand) {
        return (PlatformArmorStand) armorStand;
    }

    public static PlatformDisplay internal(Display display) {
        return (PlatformDisplay) display;
    }

    public static PlatformItemDisplay internal(ItemDisplay display) {
        return (PlatformItemDisplay) display;
    }

    public static PlatformTextDisplay internal(TextDisplay display) {
        return (PlatformTextDisplay) display;
    }

    public static PlatformWorld internal(World world) {
        return (PlatformWorld) world;
    }

    public static PlatformBlock internal(Block block) {
        return (PlatformBlock) block;
    }

    public static PlatformBlockData internal(BlockData blockData) {
        return (PlatformBlockData) blockData;
    }

    public static PlatformEntityType internal(EntityType type) {
        return (PlatformEntityType) type;
    }

    public static PlatformPose internal(Pose pose) {
        return (PlatformPose) pose;
    }

    public static PlatformItemStack internal(ItemStack item) {
        return (PlatformItemStack) item;
    }

    public static PlatformItemType internal(ItemType type) {
        return (PlatformItemType) type;
    }

    public static PlatformProfile internal(Profile profile) {
        return (PlatformProfile) profile;
    }
}
