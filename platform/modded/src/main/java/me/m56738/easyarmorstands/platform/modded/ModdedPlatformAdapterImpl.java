package me.m56738.easyarmorstands.platform.modded;

import me.m56738.easyarmorstands.platform.api.block.Block;
import me.m56738.easyarmorstands.platform.api.block.BlockData;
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
import me.m56738.easyarmorstands.platform.api.util.MainHand;
import me.m56738.easyarmorstands.platform.api.util.Rotations;
import me.m56738.easyarmorstands.platform.api.world.World;
import me.m56738.easyarmorstands.platform.modded.api.ModdedPlatformAdapter;
import me.m56738.easyarmorstands.platform.modded.block.ModdedBlock;
import me.m56738.easyarmorstands.platform.modded.block.ModdedBlockData;
import me.m56738.easyarmorstands.platform.modded.entity.ModdedEntity;
import me.m56738.easyarmorstands.platform.modded.entity.ModdedEntityType;
import me.m56738.easyarmorstands.platform.modded.entity.ModdedPlayer;
import me.m56738.easyarmorstands.platform.modded.entity.ModdedPose;
import me.m56738.easyarmorstands.platform.modded.inventory.ModdedItemStack;
import me.m56738.easyarmorstands.platform.modded.inventory.ModdedItemType;
import me.m56738.easyarmorstands.platform.modded.profile.ModdedProfile;
import me.m56738.easyarmorstands.platform.modded.world.ModdedWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NullMarked;

@NullMarked
public record ModdedPlatformAdapterImpl(ModdedPlatform platform) implements ModdedPlatformAdapter {
    @Override
    public Entity fromNative(net.minecraft.world.entity.Entity entity) {
        return ModdedEntity.fromNative(platform, entity);
    }

    @Override
    public net.minecraft.world.entity.Entity toNative(Entity entity) {
        return ModdedEntity.toNative(entity);
    }

    @Override
    public Player fromNative(ServerPlayer player) {
        return ModdedPlayer.fromNative(platform, player);
    }

    @Override
    public ServerPlayer toNative(Player player) {
        return ModdedPlayer.toNative(player);
    }

    @Override
    public EntityType fromNative(net.minecraft.world.entity.EntityType<?> type) {
        return ModdedEntityType.fromNative(platform, type);
    }

    @Override
    public net.minecraft.world.entity.EntityType<?> toNative(EntityType type) {
        return ModdedEntityType.toNative(type);
    }

    @Override
    public World fromNative(ServerLevel level) {
        return ModdedWorld.fromNative(platform, level);
    }

    @Override
    public ServerLevel toNative(World world) {
        return ModdedWorld.toNative(world);
    }

    @Override
    public Block fromNative(ServerLevel level, BlockPos pos) {
        return ModdedBlock.fromNative(platform, level, pos);
    }

    @Override
    public BlockData fromNative(BlockState state) {
        return ModdedBlockData.fromNative(platform, state);
    }

    @Override
    public BlockState toNative(BlockData data) {
        return ModdedBlockData.toNative(data);
    }

    @Override
    public ItemStack fromNative(net.minecraft.world.item.ItemStack item) {
        return ModdedItemStack.fromNative(platform, item);
    }

    @Override
    public net.minecraft.world.item.ItemStack toNative(ItemStack item) {
        return ModdedItemStack.toNative(item);
    }

    @Override
    public ItemType fromNative(Item item) {
        return ModdedItemType.fromNative(platform, item);
    }

    @Override
    public Item toNative(ItemType type) {
        return ModdedItemType.toNative(type);
    }

    @Override
    public Rotations fromNative(net.minecraft.core.Rotations value) {
        return ModdedAdapter.fromNative(value);
    }

    @Override
    public net.minecraft.core.Rotations toNative(Rotations value) {
        return ModdedAdapter.toNative(value);
    }

    @Override
    public EquipmentSlot fromNative(net.minecraft.world.entity.EquipmentSlot value) {
        return ModdedAdapter.fromNative(value);
    }

    @Override
    public net.minecraft.world.entity.EquipmentSlot toNative(EquipmentSlot value) {
        return ModdedAdapter.toNative(value);
    }

    @Override
    public MainHand fromNative(net.minecraft.world.entity.HumanoidArm value) {
        return ModdedAdapter.fromNative(value);
    }

    @Override
    public net.minecraft.world.entity.HumanoidArm toNative(MainHand value) {
        return ModdedAdapter.toNative(value);
    }

    @Override
    public Display.Billboard fromNative(net.minecraft.world.entity.Display.BillboardConstraints value) {
        return ModdedAdapter.fromNative(value);
    }

    @Override
    public net.minecraft.world.entity.Display.BillboardConstraints toNative(Display.Billboard value) {
        return ModdedAdapter.toNative(value);
    }

    @Override
    public Display.Brightness fromNative(net.minecraft.util.Brightness value) {
        return ModdedAdapter.fromNative(value);
    }

    @Override
    public net.minecraft.util.Brightness toNative(Display.Brightness value) {
        return ModdedAdapter.toNative(value);
    }

    @Override
    public TextDisplay.TextAlignment fromNative(net.minecraft.world.entity.Display.TextDisplay.Align value) {
        return ModdedAdapter.fromNative(value);
    }

    @Override
    public net.minecraft.world.entity.Display.TextDisplay.Align toNative(TextDisplay.TextAlignment value) {
        return ModdedAdapter.toNative(value);
    }

    @Override
    public ItemDisplay.ItemDisplayTransform fromNative(net.minecraft.world.item.ItemDisplayContext value) {
        return ModdedAdapter.fromNative(value);
    }

    @Override
    public net.minecraft.world.item.ItemDisplayContext toNative(ItemDisplay.ItemDisplayTransform value) {
        return ModdedAdapter.toNative(value);
    }

    @Override
    public Pose fromNative(net.minecraft.world.entity.Pose value) {
        return ModdedPose.fromNative(platform, value);
    }

    @Override
    public net.minecraft.world.entity.Pose toNative(Pose value) {
        return ModdedPose.toNative(value);
    }

    @Override
    public Profile fromNative(net.minecraft.world.item.component.ResolvableProfile value) {
        return ModdedProfile.fromNative(platform, value);
    }

    @Override
    public net.minecraft.world.item.component.ResolvableProfile toNative(Profile value) {
        return ModdedProfile.toNative(value);
    }
}
