package me.m56738.easyarmorstands.menu;

import me.m56738.easyarmorstands.menu.click.MenuClick;
import me.m56738.easyarmorstands.menu.click.MenuClickInterceptor;
import me.m56738.easyarmorstands.menu.slot.MenuSlot;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.inventory.PlatformInventoryHolder;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

@ApiStatus.NonExtendable
public interface Menu extends PlatformInventoryHolder {
    static int index(int row, int column) {
        return 9 * row + column;
    }

    @Contract(pure = true)
    int getSize();

    @Contract(pure = true)
    @Nullable MenuSlot getSlot(int index);

    void close(@NotNull PlatformPlayer player);

    @Nullable ItemStack getItem(int index);

    void updateItem(int index);

    void updateItem(@NotNull MenuSlot slot);

    void updateItems(@NotNull Predicate<@NotNull MenuSlot> predicate);

    void queueTask(@NotNull Runnable task);

    void interceptNextClick(@NotNull MenuClickInterceptor interceptor);

    void addCloseListener(@NotNull MenuCloseListener listener);

    void onClick(@NotNull MenuClick click);
}
