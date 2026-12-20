package me.m56738.easyarmorstands.platform.inventory;

import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.api.inventory.ItemType;
import me.m56738.easyarmorstands.platform.api.profile.Profile;
import me.m56738.easyarmorstands.platform.profile.PlatformProfile;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

import java.util.List;

public interface PlatformItemStack extends ItemStack {
    Component displayName();

    Component effectiveName();

    boolean isEmpty();

    @Nullable PlatformProfile getProfile();

    PlatformItemStack withType(ItemType type);

    PlatformItemStack withCustomName(Component customName);

    PlatformItemStack withItemName(Component itemName);

    PlatformItemStack withHideTooltip(boolean hideTooltip);

    PlatformItemStack withCustomModelData(@Nullable Integer data);

    PlatformItemStack withItemModel(@Nullable Key itemModel);

    PlatformItemStack withEnchantmentGlintOverride(boolean value);

    PlatformItemStack withLore(List<Component> lore);

    PlatformItemStack withProfile(Profile profile);

    PlatformItemStack withHiddenComponents();
}
