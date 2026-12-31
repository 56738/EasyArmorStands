package me.m56738.easyarmorstands.modded.session;

import me.m56738.easyarmorstands.modded.EasyArmorStandsModdedImpl;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.modded.inventory.ModdedItemStack;
import me.m56738.easyarmorstands.session.SessionToolProvider;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.CustomData;

import java.util.Locale;

public class ModdedSessionToolProvider implements SessionToolProvider {
    private static final String KEY = "easyarmorstands:tool";
    private final EasyArmorStandsModdedImpl eas;

    public ModdedSessionToolProvider(EasyArmorStandsModdedImpl eas) {
        this.eas = eas;
    }

    @Override
    public ItemStack createTool(Locale locale) {
        net.minecraft.world.item.ItemStack item = ModdedItemStack.toNative(eas.getConfiguration().tool.createToolItemStack(eas.platform()));
        CustomData data = item.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = data.copyTag();
        tag.putBoolean(KEY, true);
        item.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        item.remove(DataComponents.COOKING_FUEL);
        return ModdedItemStack.fromNative(eas.platform(), item);
    }

    @Override
    public boolean isTool(ItemStack item) {
        return isTool(ModdedItemStack.toNative(item));
    }

    public boolean isTool(DataComponentGetter item) {
        CustomData data = item.get(DataComponents.CUSTOM_DATA);
        if (data != null) {
            return data.copyTag().getBooleanOr(KEY, false);
        }
        return false;
    }
}
