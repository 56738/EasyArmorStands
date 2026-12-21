package me.m56738.easyarmorstands.platform.modded.api;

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
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.ApiStatus;

/**
 * Converts between Minecraft types and the EasyArmorStands types used in the API.
 */
@ApiStatus.NonExtendable
public interface ModdedPlatformAdapter {
    Entity fromNative(net.minecraft.world.entity.Entity entity);

    net.minecraft.world.entity.Entity toNative(Entity entity);

    Player fromNative(ServerPlayer player);

    ServerPlayer toNative(Player player);

    EntityType fromNative(net.minecraft.world.entity.EntityType<?> type);

    net.minecraft.world.entity.EntityType<?> toNative(EntityType type);

    World fromNative(ServerLevel level);

    ServerLevel toNative(World world);

    Block fromNative(ServerLevel level, BlockPos pos);

    BlockData fromNative(BlockState state);

    BlockState toNative(BlockData data);

    ItemStack fromNative(net.minecraft.world.item.ItemStack item);

    net.minecraft.world.item.ItemStack toNative(ItemStack item);

    ItemType fromNative(Item item);

    Item toNative(ItemType type);

    Rotations fromNative(net.minecraft.core.Rotations value);

    net.minecraft.core.Rotations toNative(Rotations value);

    EquipmentSlot fromNative(net.minecraft.world.entity.EquipmentSlot value);

    net.minecraft.world.entity.EquipmentSlot toNative(EquipmentSlot value);

    MainHand fromNative(net.minecraft.world.entity.HumanoidArm value);

    net.minecraft.world.entity.HumanoidArm toNative(MainHand value);

    Display.Billboard fromNative(net.minecraft.world.entity.Display.BillboardConstraints value);

    net.minecraft.world.entity.Display.BillboardConstraints toNative(Display.Billboard value);

    Display.Brightness fromNative(net.minecraft.util.Brightness value);

    net.minecraft.util.Brightness toNative(Display.Brightness value);

    TextDisplay.TextAlignment fromNative(net.minecraft.world.entity.Display.TextDisplay.Align value);

    net.minecraft.world.entity.Display.TextDisplay.Align toNative(TextDisplay.TextAlignment value);

    ItemDisplay.ItemDisplayTransform fromNative(net.minecraft.world.item.ItemDisplayContext value);

    net.minecraft.world.item.ItemDisplayContext toNative(ItemDisplay.ItemDisplayTransform value);

    Pose fromNative(net.minecraft.world.entity.Pose value);

    net.minecraft.world.entity.Pose toNative(Pose value);

    Profile fromNative(net.minecraft.world.item.component.ResolvableProfile value);

    net.minecraft.world.item.component.ResolvableProfile toNative(Profile value);
}
