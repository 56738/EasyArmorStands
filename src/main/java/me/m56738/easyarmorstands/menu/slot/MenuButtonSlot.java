package me.m56738.easyarmorstands.menu.slot;

import me.m56738.easyarmorstands.api.menu.button.MenuButton;
import me.m56738.easyarmorstands.api.menu.button.MenuIcon;
import me.m56738.easyarmorstands.api.menu.click.MenuClickContext;
import me.m56738.easyarmorstands.menu.button.MenuSlotButton;
import me.m56738.easyarmorstands.menu.click.MenuClick;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.message.MessageStyle;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemStack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.translation.GlobalTranslator;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Locale;

@NullMarked
public class MenuButtonSlot implements MenuSlot {
    public static final Style FALLBACK_STYLE = Style.style(
            NamedTextColor.WHITE,
            TextDecoration.ITALIC.withState(false));
    private final MenuButton button;

    private MenuButtonSlot(MenuButton button) {
        this.button = button;
    }

    public static MenuSlot toSlot(MenuButton button) {
        if (button instanceof MenuSlotButton menuSlotButton) {
            return menuSlotButton.getSlot();
        } else {
            return new MenuButtonSlot(button);
        }
    }

    public static ItemStack createItem(MenuIcon icon, Component name, Component value, List<Component> description, Locale locale) {
        PlatformItemStack item = PlatformTypes.internal(icon.asItem());

        if (name == Component.empty() && description.isEmpty()) {
            return item.withHideTooltip(true);
        }

        return item
                .withCustomName(formatCustomName(name, value, locale))
                .withLore(description.stream()
                        .map(c -> format(c, MessageStyle.BUTTON_DESCRIPTION, locale))
                        .toList())
                .withHiddenComponents();
    }

    public static Component formatCustomName(Component name, Component value, Locale locale) {
        TextComponent.Builder builder = Component.text()
                .append(format(name, MessageStyle.BUTTON_NAME, locale));
        if (value != Component.empty()) {
            builder.append(Component.text(": ", FALLBACK_STYLE));
            builder.append(GlobalTranslator.render(value, locale)
                    .applyFallbackStyle(TextDecoration.ITALIC.withState(false)));
        }
        return builder.build();
    }

    public static Component format(Component component, MessageStyle style, Locale locale) {
        return render(Message.format(style, component), locale);
    }

    public static Component render(Component component, Locale locale) {
        return GlobalTranslator.render(component, locale).applyFallbackStyle(FALLBACK_STYLE);
    }

    public MenuButton getButton() {
        return button;
    }

    @Override
    public @Nullable ItemStack getItem(Locale locale) {
        if (button instanceof MenuSlotButton menuSlotButton) {
            return menuSlotButton.getItem(locale);
        }
        return createItem(button.getIcon(), button.getName(), button.getValue(), button.getDescription(), locale);
    }

    @Override
    public void onClick(MenuClick click) {
        if (button instanceof MenuSlotButton menuSlotButton) {
            menuSlotButton.getSlot().onClick(click);
            return;
        }
        button.onClick(new MenuClickContext() {
            @Override
            public PlatformPlayer getPlayer() {
                return click.player();
            }

            @Override
            public boolean isLeftClick() {
                return click.isLeftClick();
            }

            @Override
            public boolean isRightClick() {
                return click.isRightClick();
            }

            @Override
            public boolean isShiftClick() {
                return click.isShiftClick();
            }

            @Override
            public void closeMenu() {
                click.close();
            }

            @Override
            public void updateMenu() {
                click.menu().updateItems(slot -> true);
            }
        });
        click.updateItem();
    }
}
