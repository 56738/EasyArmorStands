package me.m56738.easyarmorstands.menu.slot;

import me.m56738.easyarmorstands.menu.click.MenuClick;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

public interface MenuSlot {
    @Nullable ItemStack getItem(Locale locale);

    void onClick(MenuClick click);
}
