package me.m56738.easyarmorstands.menu;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.menu.click.MenuClick;
import me.m56738.easyarmorstands.menu.click.MenuClickInterceptor;
import me.m56738.easyarmorstands.menu.slot.MenuSlot;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.event.callback.MenuClickCallback;
import me.m56738.easyarmorstands.platform.event.callback.MenuDragCallback;
import me.m56738.easyarmorstands.platform.inventory.PlatformInventory;
import net.kyori.adventure.audience.Audience;
import org.jetbrains.annotations.Nullable;

public class MenuListener implements MenuClickCallback, MenuDragCallback {
    private final EasyArmorStandsCommon eas;

    public MenuListener(EasyArmorStandsCommon eas) {
        this.eas = eas;
    }

    @Override
    public boolean onClick(PlatformPlayer player, PlatformInventory inventory, int slot, ClickOptions options) {
        if (!(inventory.getHolder() instanceof Menu menu)) {
            return false;
        }

        if (slot >= menu.getSize()) {
            // Not the upper inventory
            return false;
        }

        menu.onClick(new SingleClick(eas, player, menu, slot, options));
        return true;
    }

    @Override
    public boolean onDrag(PlatformPlayer player, PlatformInventory inventory) {
        // disallow dragging
        return inventory.getHolder() instanceof Menu;
    }

    private static abstract class Click implements MenuClick {
        private final Menu menu;
        private final @Nullable MenuSlot slot;
        private final int index;
        private final PlatformPlayer player;
        private final @Nullable Session session;

        private Click(EasyArmorStandsCommon eas, PlatformPlayer player, Menu menu, int index) {
            this.menu = menu;
            this.slot = menu.getSlot(index);
            this.index = index;
            this.player = player;
            this.session = eas.getSessionManager().getSession(player);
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
        public ItemStack cursor() {
            return player.getItemOnCursor();
        }

        @Override
        public @Nullable Session session() {
            return session;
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
        public Audience audience() {
            return player;
        }
    }

    private static class SingleClick extends Click {
        private final ClickOptions options;

        private SingleClick(EasyArmorStandsCommon eas, PlatformPlayer player, Menu menu, int index, ClickOptions options) {
            super(eas, player, menu, index);
            this.options = options;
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
        public void updateItem() {
            queueTask(() -> menu().updateItem(index()));
        }
    }
}
