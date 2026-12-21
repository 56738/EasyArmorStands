package me.m56738.easyarmorstands.menu.click;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.menu.Menu;
import me.m56738.easyarmorstands.menu.slot.MenuSlot;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import net.kyori.adventure.audience.ForwardingAudience;
import net.kyori.adventure.identity.Identity;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

@ApiStatus.NonExtendable
public interface MenuClick extends ForwardingAudience.Single {
    Menu menu();

    @Nullable MenuSlot slot();

    int index();

    PlatformPlayer player();

    @Nullable Session session();

    default Locale locale() {
        return getOrDefault(Identity.LOCALE, Locale.US);
    }

    ItemStack cursor();

    void close();

    void updateItem();

    void updateItem(MenuSlot slot);

    void queueTask(Runnable task);

    void interceptNextClick(MenuClickInterceptor interceptor);

    boolean isLeftClick();

    boolean isRightClick();

    boolean isShiftClick();
}
