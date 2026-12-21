package me.m56738.easyarmorstands.menu.button;

import me.m56738.easyarmorstands.api.menu.button.MenuButton;
import me.m56738.easyarmorstands.api.menu.button.MenuButtonCategory;
import me.m56738.easyarmorstands.api.menu.button.MenuIcon;
import me.m56738.easyarmorstands.api.menu.click.MenuClickContext;
import me.m56738.easyarmorstands.menu.slot.MenuButtonSlot;
import me.m56738.easyarmorstands.menu.slot.MenuSlot;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Locale;

@NullMarked
public class MenuSlotButton implements MenuButton {
    private final Key key;
    private final MenuSlot slot;
    private final MenuButtonCategory category;

    private MenuSlotButton(Key key, MenuSlot slot, MenuButtonCategory category) {
        this.key = key;
        this.slot = slot;
        this.category = category;
    }

    public static MenuButton toButton(Key key, MenuSlot slot) {
        return toButton(key, slot, MenuButtonCategory.DEFAULT);
    }

    public static MenuButton toButton(Key key, MenuSlot slot, MenuButtonCategory category) {
        if (slot instanceof MenuButtonSlot menuButtonSlot) {
            return menuButtonSlot.getButton();
        } else {
            return new MenuSlotButton(key, slot, category);
        }
    }

    public MenuSlot getSlot() {
        return slot;
    }

    @Override
    public Key key() {
        return key;
    }

    @Override
    public MenuIcon getIcon() {
        throw new UnsupportedOperationException();
    }

    @Override
    public MenuButtonCategory getCategory() {
        return category;
    }

    @Override
    public Component getName() {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<Component> getDescription() {
        throw new UnsupportedOperationException();
    }

    public @Nullable ItemStack getItem(Locale locale) {
        return slot.getItem(locale);
    }

    @Override
    public void onClick(MenuClickContext context) {
        throw new UnsupportedOperationException();
    }
}
