package me.m56738.easyarmorstands.config;

import me.m56738.easyarmorstands.platform.Platform;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemStack;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemType;
import me.m56738.easyarmorstands.registry.ItemTypeKeys;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.jspecify.annotations.Nullable;

import java.util.NoSuchElementException;

public class ItemConfig {
    private static final Component TOOL_NAME = Component.text("EasyArmorStands", NamedTextColor.GOLD)
            .decoration(TextDecoration.ITALIC, false);

    public Key type = ItemTypeKeys.AIR;
    public @Nullable Key itemModel = null;

    public static ItemConfig defaultTool() {
        ItemConfig config = new ItemConfig();
        config.type = Key.key("blaze_rod");
        return config;
    }

    public PlatformItemStack createItemStack(Platform platform) {
        PlatformItemType itemType;
        try {
            itemType = PlatformTypes.internal(platform.getItemType(type));
        } catch (NoSuchElementException e) {
            itemType = PlatformTypes.internal(platform.getItemType(ItemTypeKeys.AIR));
        }
        return itemType.createItemStack(1)
                .withItemModel(itemModel);
    }

    public PlatformItemStack createToolItemStack(Platform platform) {
        return createItemStack(platform).withCustomName(TOOL_NAME);
    }
}
