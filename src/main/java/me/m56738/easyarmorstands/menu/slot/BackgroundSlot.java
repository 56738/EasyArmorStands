package me.m56738.easyarmorstands.menu.slot;

import me.m56738.easyarmorstands.menu.click.MenuClick;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

public class BackgroundSlot implements MenuSlot {
    private final ItemStack item;

    public BackgroundSlot(ItemStack item) {
        this.item = item;
    }

    @Override
    public ItemStack getItem(Locale locale) {
        return item;
    }

    @Override
    public void onClick(@NotNull MenuClick click) {
        if (click.isRightClick() && PlatformTypes.internal(click.cursor()).isEmpty()) {
            click.close();
        }
    }
}
