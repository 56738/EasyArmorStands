package me.m56738.easyarmorstands.platform.entity;

import me.m56738.easyarmorstands.platform.api.entity.Player;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.inventory.PlatformInventory;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemStack;
import me.m56738.easyarmorstands.platform.inventory.PlatformPlayerInventory;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

public interface PlatformPlayer extends PlatformLivingEntity, Player, Audience {
    boolean hasPermission(String permission);

    boolean isCreativeMode();

    boolean isSneaking();

    void setItemOnCursor(@Nullable ItemStack item);

    boolean isOnline();

    Locale locale();

    PlatformPlayerInventory getInventory();

    boolean canSee(PlatformEntity entity);

    PlatformItemStack getItemOnCursor();

    void openInventory(PlatformInventory inventory);

    void closeInventory();

    boolean isInventoryOpen(PlatformInventory inventory);

    boolean isFlying();

    void dropItem(ItemStack item);

    Component displayName();
}
