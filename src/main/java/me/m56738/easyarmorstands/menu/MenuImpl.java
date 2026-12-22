package me.m56738.easyarmorstands.menu;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.menu.click.MenuClick;
import me.m56738.easyarmorstands.menu.click.MenuClickInterceptor;
import me.m56738.easyarmorstands.menu.slot.MenuSlot;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.inventory.ClickOptions;
import me.m56738.easyarmorstands.platform.inventory.PlatformInventory;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.translation.GlobalTranslator;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

public class MenuImpl implements Menu {
    private final EasyArmorStandsCommon eas;
    private final PlatformInventory inventory;
    private final MenuSlot[] slots;
    private final Locale locale;
    private final List<MenuCloseListener> closeListeners = new ArrayList<>();
    private MenuClickInterceptor currentInterceptor;

    public MenuImpl(EasyArmorStandsCommon eas, Component title, MenuSlot[] slots, Locale locale) {
        this.eas = eas;
        this.locale = locale;
        this.inventory = eas.platform().getInventoryFactory().createInventory(this, GlobalTranslator.render(title, locale), slots.length);
        this.slots = slots;
        updateItems();
    }

    @Override
    public MenuSlot getSlot(int index) {
        if (index < 0 || index >= slots.length) {
            return null;
        }
        return slots[index];
    }

    @Override
    public int getSize() {
        return slots.length;
    }

    @Override
    public void handleClick(PlatformPlayer player, int slot, ClickOptions options) {
        onClick(new MenuClickImpl(this, slot, player, eas.getSessionManager().getSession(player), options));
    }

    @Override
    public void onClick(MenuClick click) {
        MenuSlot slot = click.slot();
        if (slot == null) {
            return;
        }

        MenuClickInterceptor interceptor = currentInterceptor;
        if (interceptor != null) {
            currentInterceptor = null;
            interceptor.interceptClick(click);
            return;
        }

        slot.onClick(click);
    }

    public void updateItems() {
        for (int i = 0; i < slots.length; i++) {
            updateItem(i);
        }
    }

    @Override
    public void updateItems(Predicate<MenuSlot> predicate) {
        for (int i = 0; i < slots.length; i++) {
            MenuSlot slot = slots[i];
            if (slot != null && predicate.test(slot)) {
                inventory.setItem(i, slot.getItem(locale));
            }
        }
    }

    @Override
    public @Nullable ItemStack getItem(int index) {
        MenuSlot slot = slots[index];
        if (slot != null) {
            return slot.getItem(locale);
        }
        return null;
    }

    @Override
    public void updateItem(int index) {
        MenuSlot slot = slots[index];
        if (slot != null) {
            inventory.setItem(index, slot.getItem(locale));
        }
    }

    @Override
    public void updateItem(MenuSlot slot) {
        ItemStack item = slot.getItem(locale);
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] == slot) {
                inventory.setItem(i, item);
            }
        }
    }

    @Override
    public void queueTask(Runnable task) {
        eas.platform().getScheduler().runTask(task);
    }

    @Override
    public PlatformInventory getInventory() {
        return inventory;
    }

    @Override
    public void interceptNextClick(MenuClickInterceptor interceptor) {
        currentInterceptor = interceptor;
    }

    @Override
    public void addCloseListener(MenuCloseListener listener) {
        closeListeners.add(listener);
    }

    @Override
    public void close(PlatformPlayer player) {
        for (MenuCloseListener listener : closeListeners) {
            listener.onClose(player, this);
        }
        if (player.isInventoryOpen(inventory)) {
            player.closeInventory();
        }
    }
}
