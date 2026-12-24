package me.m56738.easyarmorstands.menu.slot;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.menu.button.MenuIcon;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.Transaction;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.menu.click.MenuClick;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemStack;
import me.m56738.easyarmorstands.registry.ItemTypeKeys;
import net.kyori.adventure.text.Component;

import java.util.List;
import java.util.Locale;

public class ItemPropertySlot implements MenuSlot {
    private final EasyArmorStandsCommon eas;
    private final Property<ItemStack> property;

    public ItemPropertySlot(EasyArmorStandsCommon eas, Property<ItemStack> property) {
        this.eas = eas;
        this.property = property;
    }

    public Property<ItemStack> getProperty() {
        return property;
    }

    @Override
    public ItemStack getItem(Locale locale) {
        PlatformItemStack item = PlatformTypes.internal(property.getValue());
        if (item.isEmpty()) {
            return MenuButtonSlot.createItem(
                    MenuIcon.of(eas.platform().getItemType(ItemTypeKeys.GLASS_PANE).createItemStack()),
                    property.getDefinition().getName(),
                    Component.empty(),
                    List.of(),
                    locale);
        } else {
            return item.withCustomName(MenuButtonSlot.formatCustomName(property.getDefinition().getName(), item.effectiveName(), locale));
        }
    }

    @Override
    public void onClick(MenuClick click) {
        if (click.isShiftClick()) {
            eas.getClipboard(click.player())
                    .handlePropertyShiftClick(property);
            return;
        }

        if (!property.getDefinition().canChange(click.player())) {
            return;
        }

        if (!click.isLeftClick()) {
            return;
        }

        click.queueTask(() -> {
            // Event is still cancelled, swap the items ourselves to prevent duplication
            ItemStack itemInCursor = click.cursor();
            ItemStack itemInProperty = property.getValue();
            try (Transaction transaction = eas.getTransactionFactory().begin(click.player())) {
                transaction.set(property, itemInCursor);
                click.player().setItemOnCursor(itemInProperty);
                transaction.commit();
            } catch (ValueChangeException e) {
                PlatformTypes.internal(click.player()).sendMessage(Message.error(e.getReason()));
                return;
            }
            click.menu().updateItem(click.index());
        });
    }
}
