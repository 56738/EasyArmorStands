package me.m56738.easyarmorstands.menu.layout;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.EasyArmorStands;
import me.m56738.easyarmorstands.api.menu.button.MenuButton;
import me.m56738.easyarmorstands.api.menu.button.MenuButtonCategory;
import me.m56738.easyarmorstands.menu.Menu;
import me.m56738.easyarmorstands.menu.MenuCreator;
import me.m56738.easyarmorstands.menu.button.DestroyButton;
import me.m56738.easyarmorstands.menu.button.MenuButtonFactory;
import me.m56738.easyarmorstands.menu.button.MenuSlotButton;
import me.m56738.easyarmorstands.menu.slot.BackgroundSlot;
import me.m56738.easyarmorstands.menu.slot.MenuButtonSlot;
import me.m56738.easyarmorstands.platform.api.inventory.EquipmentSlot;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemType;
import me.m56738.easyarmorstands.registry.ItemTypeKeys;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Queue;
import java.util.Set;

public class MenuLayout {
    public static final MenuButtonFactory PRIMARY_BACKGROUND = createBackground(ItemTypeKeys.LIGHT_BLUE_STAINED_GLASS_PANE);
    public static final MenuButtonFactory SECONDARY_BACKGROUND = createBackground(ItemTypeKeys.YELLOW_STAINED_GLASS_PANE);
    private final EasyArmorStandsCommon eas;
    private final List<RuleEntry> rules;

    MenuLayout(EasyArmorStandsCommon eas, List<RuleEntry> rules) {
        this.eas = eas;
        this.rules = rules;
    }

    public static MenuButtonFactory createBackground(Key itemTypeKey) {
        return e -> createBackground(e.platform().getItemType(itemTypeKey));
    }

    public static MenuButton createBackground(PlatformItemType itemType) {
        ItemStack item = itemType.createItemStack().withHideTooltip(true);
        return MenuSlotButton.toButton(
                EasyArmorStands.key("background"),
                new BackgroundSlot(item));
    }

    public static MenuLayout createDefault(EasyArmorStandsCommon eas) {
        MenuLayoutBuilder builder = new MenuLayoutBuilder(eas);
        builder.addRule(0, 8, b -> b instanceof DestroyButton);
        for (int column = 0; column < 9; column++) {
            builder.addRule(0, column, MenuLayoutRule.category(MenuButtonCategory.HEADER));
        }
        for (int column = 0; column < 9; column++) {
            builder.addRule(5, column, MenuLayoutRule.category(MenuButtonCategory.FOOTER));
        }
        for (int row = 1; row < 5; row++) {
            for (int column = 0; column < 9; column++) {
                builder.addRule(row, column, MenuLayoutRule.matchAll());
            }
        }
        for (int column = 0; column < 9; column++) {
            builder.addRule(0, column, MenuLayoutRule.background(SECONDARY_BACKGROUND));
        }
        for (int row = 1; row < 5; row++) {
            for (int column = 0; column < 9; column++) {
                builder.addRule(row, column, MenuLayoutRule.background(PRIMARY_BACKGROUND));
            }
        }
        for (int column = 0; column < 9; column++) {
            builder.addRule(5, column, MenuLayoutRule.background(SECONDARY_BACKGROUND));
        }
        return builder.build();
    }

    public static MenuLayout createEquipment(EasyArmorStandsCommon eas) {
        MenuLayoutBuilder builder = new MenuLayoutBuilder(eas);
        builder.addRule(0, 8, b -> b instanceof DestroyButton);
        for (int column = 0; column < 9; column++) {
            builder.addRule(0, column, MenuLayoutRule.category(MenuButtonCategory.HEADER));
        }
        for (int column = 4; column < 9; column++) {
            builder.addRule(5, column, MenuLayoutRule.category(MenuButtonCategory.FOOTER));
        }
        builder.addRule(2, 1, MenuLayoutRule.equipmentSlot(EquipmentSlot.HEAD));
        builder.addRule(3, 0, MenuLayoutRule.equipmentSlot(EquipmentSlot.OFF_HAND));
        builder.addRule(3, 1, MenuLayoutRule.equipmentSlot(EquipmentSlot.CHEST));
        builder.addRule(3, 2, MenuLayoutRule.equipmentSlot(EquipmentSlot.HAND));
        builder.addRule(4, 1, MenuLayoutRule.equipmentSlot(EquipmentSlot.LEGS));
        builder.addRule(5, 1, MenuLayoutRule.equipmentSlot(EquipmentSlot.FEET));
        for (int row = 1; row < 5; row++) {
            for (int column = 4; column < 9; column++) {
                builder.addRule(row, column, MenuLayoutRule.matchAll());
            }
        }
        for (int column = 0; column < 9; column++) {
            builder.addRule(0, column, MenuLayoutRule.background(SECONDARY_BACKGROUND));
        }
        for (int row = 1; row < 5; row++) {
            for (int column = 0; column < 9; column++) {
                builder.addRule(row, column, MenuLayoutRule.background(PRIMARY_BACKGROUND));
            }
        }
        for (int column = 0; column < 4; column++) {
            builder.addRule(5, column, MenuLayoutRule.background(PRIMARY_BACKGROUND));
        }
        for (int column = 4; column < 9; column++) {
            builder.addRule(5, column, MenuLayoutRule.background(SECONDARY_BACKGROUND));
        }
        return builder.build();
    }

    public static MenuLayout createSimple(EasyArmorStandsCommon eas) {
        MenuLayoutBuilder builder = new MenuLayoutBuilder(eas);
        for (int row = 0; row < 6; row++) {
            for (int column = 0; column < 9; column++) {
                builder.addRule(row, column, MenuLayoutRule.matchAll());
            }
        }
        for (int row = 0; row < 6; row++) {
            for (int column = 0; column < 9; column++) {
                builder.addRule(row, column, MenuLayoutRule.background(PRIMARY_BACKGROUND));
            }
        }
        return builder.build();
    }

    public Menu createMenu(Component title, Locale locale, Collection<MenuButton> buttons) {
        MenuCreator creator = new MenuCreator(eas, locale);
        creator.setTitle(title);
        Set<Integer> filledSlots = new HashSet<>();
        LinkedList<MenuButton> queue = new LinkedList<>(buttons);
        for (RuleEntry entry : rules) {
            int row = entry.row();
            int column = entry.column();
            int index = 9 * row + column;
            if (filledSlots.contains(index)) {
                continue;
            }
            MenuLayoutRule rule = entry.rule();
            MenuButton button = matchButton(rule, queue);
            if (button != null) {
                filledSlots.add(index);
                creator.setSlot(index, MenuButtonSlot.toSlot(button));
            }
        }
        return creator.build();
    }

    private @Nullable MenuButton matchButton(MenuLayoutRule rule, Queue<MenuButton> queue) {
        Iterator<MenuButton> iterator = queue.iterator();
        while (iterator.hasNext()) {
            MenuButton button = iterator.next();
            if (rule.matches(button)) {
                iterator.remove();
                return button;
            }
        }
        MenuButtonFactory fallback = rule.fallback();
        if (fallback != null) {
            return fallback.create(eas);
        }
        return null;
    }

    record RuleEntry(int row, int column, MenuLayoutRule rule) {
    }
}
