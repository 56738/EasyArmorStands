package me.m56738.easyarmorstands.platform.paper.api;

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
import me.m56738.easyarmorstands.platform.api.inventory.EquipmentSlot;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.api.inventory.ItemType;
import me.m56738.easyarmorstands.platform.api.profile.Profile;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.api.util.MainHand;
import me.m56738.easyarmorstands.platform.api.util.Rotations;
import me.m56738.easyarmorstands.platform.api.world.World;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

/**
 * Converts between Paper types and the EasyArmorStands types used in the API.
 */
@SuppressWarnings("UnstableApiUsage")
@ApiStatus.NonExtendable
public interface PaperPlatformAdapter {
    Entity fromNative(org.bukkit.entity.Entity entity);

    org.bukkit.entity.Entity toNative(Entity entity);

    Player fromNative(org.bukkit.entity.Player player);

    org.bukkit.entity.Player toNative(Player player);

    EntityType fromNative(org.bukkit.entity.EntityType type);

    org.bukkit.entity.EntityType toNative(EntityType type);

    World fromNative(org.bukkit.World world);

    org.bukkit.World toNative(World world);

    Location fromNative(org.bukkit.Location location);

    org.bukkit.Location toNative(Location location);

    Block fromNative(org.bukkit.block.Block block);

    org.bukkit.block.Block toNative(Block block);

    BlockData fromNative(org.bukkit.block.data.BlockData data);

    org.bukkit.block.data.BlockData toNative(BlockData data);

    /**
     * @param item the item, {@code null} is treated as an empty item
     */
    ItemStack fromNative(org.bukkit.inventory.@Nullable ItemStack item);

    org.bukkit.inventory.ItemStack toNative(ItemStack item);

    ItemType fromNative(org.bukkit.inventory.ItemType type);

    org.bukkit.inventory.ItemType toNative(ItemType type);

    Rotations fromNative(io.papermc.paper.math.Rotations value);

    io.papermc.paper.math.Rotations toNative(Rotations value);

    EquipmentSlot fromNative(org.bukkit.inventory.EquipmentSlot value);

    org.bukkit.inventory.EquipmentSlot toNative(EquipmentSlot value);

    MainHand fromNative(org.bukkit.inventory.MainHand value);

    org.bukkit.inventory.MainHand toNative(MainHand value);

    ArmorStand.LockType fromNative(org.bukkit.entity.ArmorStand.LockType value);

    org.bukkit.entity.ArmorStand.LockType toNative(ArmorStand.LockType value);

    Display.Billboard fromNative(org.bukkit.entity.Display.Billboard value);

    org.bukkit.entity.Display.Billboard toNative(Display.Billboard value);

    Display.Brightness fromNative(org.bukkit.entity.Display.Brightness value);

    org.bukkit.entity.Display.Brightness toNative(Display.Brightness value);

    TextDisplay.TextAlignment fromNative(org.bukkit.entity.TextDisplay.TextAlignment value);

    org.bukkit.entity.TextDisplay.TextAlignment toNative(TextDisplay.TextAlignment value);

    ItemDisplay.ItemDisplayTransform fromNative(org.bukkit.entity.ItemDisplay.ItemDisplayTransform value);

    org.bukkit.entity.ItemDisplay.ItemDisplayTransform toNative(ItemDisplay.ItemDisplayTransform value);

    Pose fromNative(org.bukkit.entity.Pose value);

    org.bukkit.entity.Pose toNative(Pose value);

    Profile fromNative(io.papermc.paper.datacomponent.item.ResolvableProfile value);

    io.papermc.paper.datacomponent.item.ResolvableProfile toNative(Profile value);
}
