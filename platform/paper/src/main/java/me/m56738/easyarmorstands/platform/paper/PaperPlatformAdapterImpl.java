package me.m56738.easyarmorstands.platform.paper;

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
import me.m56738.easyarmorstands.platform.paper.api.PaperPlatformAdapter;
import me.m56738.easyarmorstands.platform.paper.block.PaperBlock;
import me.m56738.easyarmorstands.platform.paper.block.PaperBlockData;
import me.m56738.easyarmorstands.platform.paper.entity.PaperEntity;
import me.m56738.easyarmorstands.platform.paper.entity.PaperEntityType;
import me.m56738.easyarmorstands.platform.paper.entity.PaperPlayer;
import me.m56738.easyarmorstands.platform.paper.entity.PaperPose;
import me.m56738.easyarmorstands.platform.paper.inventory.PaperItemStack;
import me.m56738.easyarmorstands.platform.paper.inventory.PaperItemType;
import me.m56738.easyarmorstands.platform.paper.profile.PaperProfile;
import me.m56738.easyarmorstands.platform.paper.world.PaperWorld;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@SuppressWarnings("UnstableApiUsage")
public class PaperPlatformAdapterImpl implements PaperPlatformAdapter {
    @Override
    public Entity fromNative(org.bukkit.entity.Entity entity) {
        return PaperEntity.fromNative(entity);
    }

    @Override
    public org.bukkit.entity.Entity toNative(Entity entity) {
        return PaperEntity.toNative(entity);
    }

    @Override
    public Player fromNative(org.bukkit.entity.Player player) {
        return PaperPlayer.fromNative(player);
    }

    @Override
    public org.bukkit.entity.Player toNative(Player player) {
        return PaperPlayer.toNative(player);
    }

    @Override
    public EntityType fromNative(org.bukkit.entity.EntityType type) {
        return PaperEntityType.fromNative(type);
    }

    @Override
    public org.bukkit.entity.EntityType toNative(EntityType type) {
        return PaperEntityType.toNative(type);
    }

    @Override
    public World fromNative(org.bukkit.World world) {
        return PaperWorld.fromNative(world);
    }

    @Override
    public org.bukkit.World toNative(World world) {
        return PaperWorld.toNative(world);
    }

    @Override
    public Location fromNative(org.bukkit.Location location) {
        return PaperAdapter.fromNative(location);
    }

    @Override
    public org.bukkit.Location toNative(Location location) {
        return PaperAdapter.toNative(location);
    }

    @Override
    public Block fromNative(org.bukkit.block.Block block) {
        return PaperBlock.fromNative(block);
    }

    @Override
    public org.bukkit.block.Block toNative(Block block) {
        return PaperBlock.toNative(block);
    }

    @Override
    public BlockData fromNative(org.bukkit.block.data.BlockData data) {
        return PaperBlockData.fromNative(data);
    }

    @Override
    public org.bukkit.block.data.BlockData toNative(BlockData data) {
        return PaperBlockData.toNative(data);
    }

    @Override
    public ItemStack fromNative(org.bukkit.inventory.@Nullable ItemStack item) {
        return PaperItemStack.fromNative(item);
    }

    @Override
    public org.bukkit.inventory.ItemStack toNative(ItemStack item) {
        return PaperItemStack.toNative(item);
    }

    @Override
    public ItemType fromNative(org.bukkit.inventory.ItemType type) {
        return PaperItemType.fromNative(type);
    }

    @Override
    public org.bukkit.inventory.ItemType toNative(ItemType type) {
        return PaperItemType.toNative(type);
    }

    @Override
    public Rotations fromNative(io.papermc.paper.math.Rotations value) {
        return PaperAdapter.fromNative(value);
    }

    @Override
    public io.papermc.paper.math.Rotations toNative(Rotations value) {
        return PaperAdapter.toNative(value);
    }

    @Override
    public EquipmentSlot fromNative(org.bukkit.inventory.EquipmentSlot value) {
        return PaperAdapter.fromNative(value);
    }

    @Override
    public org.bukkit.inventory.EquipmentSlot toNative(EquipmentSlot value) {
        return PaperAdapter.toNative(value);
    }

    @Override
    public MainHand fromNative(org.bukkit.inventory.MainHand value) {
        return PaperAdapter.fromNative(value);
    }

    @Override
    public org.bukkit.inventory.MainHand toNative(MainHand value) {
        return PaperAdapter.toNative(value);
    }

    @Override
    public ArmorStand.LockType fromNative(org.bukkit.entity.ArmorStand.LockType value) {
        return PaperAdapter.fromNative(value);
    }

    @Override
    public org.bukkit.entity.ArmorStand.LockType toNative(ArmorStand.LockType value) {
        return PaperAdapter.toNative(value);
    }

    @Override
    public Display.Billboard fromNative(org.bukkit.entity.Display.Billboard value) {
        return PaperAdapter.fromNative(value);
    }

    @Override
    public org.bukkit.entity.Display.Billboard toNative(Display.Billboard value) {
        return PaperAdapter.toNative(value);
    }

    @Override
    public Display.Brightness fromNative(org.bukkit.entity.Display.Brightness value) {
        return PaperAdapter.fromNative(value);
    }

    @Override
    public org.bukkit.entity.Display.Brightness toNative(Display.Brightness value) {
        return PaperAdapter.toNative(value);
    }

    @Override
    public TextDisplay.TextAlignment fromNative(org.bukkit.entity.TextDisplay.TextAlignment value) {
        return PaperAdapter.fromNative(value);
    }

    @Override
    public org.bukkit.entity.TextDisplay.TextAlignment toNative(TextDisplay.TextAlignment value) {
        return PaperAdapter.toNative(value);
    }

    @Override
    public ItemDisplay.ItemDisplayTransform fromNative(org.bukkit.entity.ItemDisplay.ItemDisplayTransform value) {
        return PaperAdapter.fromNative(value);
    }

    @Override
    public org.bukkit.entity.ItemDisplay.ItemDisplayTransform toNative(ItemDisplay.ItemDisplayTransform value) {
        return PaperAdapter.toNative(value);
    }

    @Override
    public Pose fromNative(org.bukkit.entity.Pose value) {
        return PaperPose.fromNative(value);
    }

    @Override
    public org.bukkit.entity.Pose toNative(Pose value) {
        return PaperPose.toNative(value);
    }

    @Override
    public Profile fromNative(io.papermc.paper.datacomponent.item.ResolvableProfile value) {
        return PaperProfile.fromNative(value);
    }

    @Override
    public io.papermc.paper.datacomponent.item.ResolvableProfile toNative(Profile value) {
        return PaperProfile.toNative(value);
    }
}
