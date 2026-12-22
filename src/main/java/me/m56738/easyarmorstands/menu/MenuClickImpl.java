package me.m56738.easyarmorstands.menu;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.menu.click.MenuClick;
import me.m56738.easyarmorstands.menu.click.MenuClickInterceptor;
import me.m56738.easyarmorstands.menu.slot.MenuSlot;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.inventory.ClickOptions;
import net.kyori.adventure.audience.Audience;
import org.jspecify.annotations.Nullable;

class MenuClickImpl implements MenuClick {
    private final Menu menu;
    private final @Nullable MenuSlot slot;
    private final int index;
    private final PlatformPlayer player;
    private final @Nullable Session session;
    private final ClickOptions options;

    MenuClickImpl(Menu menu, int index, PlatformPlayer player, @Nullable Session session, ClickOptions options) {
        this.menu = menu;
        this.slot = menu.getSlot(index);
        this.index = index;
        this.player = player;
        this.session = session;
        this.options = options;
    }

    @Override
    public Menu menu() {
        return menu;
    }

    @Override
    public @Nullable MenuSlot slot() {
        return slot;
    }

    @Override
    public int index() {
        return index;
    }

    @Override
    public PlatformPlayer player() {
        return player;
    }

    @Override
    public @Nullable Session session() {
        return session;
    }

    @Override
    public ItemStack cursor() {
        return player.getItemOnCursor();
    }

    @Override
    public void close() {
        queueTask(() -> menu.close(player));
    }

    @Override
    public void updateItem() {
        queueTask(() -> menu.updateItem(index));
    }

    @Override
    public void updateItem(MenuSlot slot) {
        queueTask(() -> menu.updateItem(slot));
    }

    @Override
    public void queueTask(Runnable task) {
        menu.queueTask(task);
    }

    @Override
    public void interceptNextClick(MenuClickInterceptor interceptor) {
        menu.interceptNextClick(interceptor);
    }

    @Override
    public boolean isLeftClick() {
        return options.left();
    }

    @Override
    public boolean isRightClick() {
        return options.right();
    }

    @Override
    public boolean isShiftClick() {
        return options.shift();
    }

    @Override
    public Audience audience() {
        return player;
    }
}
