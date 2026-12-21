package me.m56738.easyarmorstands.menu;

import me.m56738.easyarmorstands.menu.click.MenuClick;
import me.m56738.easyarmorstands.menu.click.MenuClickInterceptor;
import me.m56738.easyarmorstands.menu.slot.MenuSlot;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.inventory.PlatformInventoryHolder;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import java.util.function.Predicate;

@ApiStatus.NonExtendable
public interface Menu extends PlatformInventoryHolder {
    static int index(int row, int column) {
        return 9 * row + column;
    }

    int getSize();

    @Nullable MenuSlot getSlot(int index);

    void close(PlatformPlayer player);

    @Nullable ItemStack getItem(int index);

    void updateItem(int index);

    void updateItem(MenuSlot slot);

    void updateItems(Predicate<MenuSlot> predicate);

    void queueTask(Runnable task);

    void interceptNextClick(MenuClickInterceptor interceptor);

    void addCloseListener(MenuCloseListener listener);

    void onClick(MenuClick click);
}
