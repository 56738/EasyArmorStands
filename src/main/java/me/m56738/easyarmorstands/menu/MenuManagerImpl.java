package me.m56738.easyarmorstands.menu;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.menu.MenuManager;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.element.ElementMenuPopulator;
import me.m56738.easyarmorstands.menu.layout.MenuLayout;
import me.m56738.easyarmorstands.menu.layout.MenuLayoutRule;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import me.m56738.easyarmorstands.platform.api.inventory.EquipmentSlot;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class MenuManagerImpl implements MenuManager {
    private final EasyArmorStandsCommon eas;

    public MenuManagerImpl(EasyArmorStandsCommon eas) {
        this.eas = eas;
    }

    @Override
    public void openElementMenu(Player apiPlayer, Element element) {
        PlatformPlayer player = PlatformTypes.internal(apiPlayer);
        MenuButtonCollector collector = new MenuButtonCollector();
        PropertyContainer properties = eas.getPropertyContainerFactory().create(element, player);
        new ElementMenuPopulator(eas).populateMenu(element, collector, player, properties);
        eas.eventDispatcher().dispatchElementMenuOpen(player, element, collector, properties);
        MenuLayout layout;
        if (collector.getButtons().stream()
                .anyMatch(MenuLayoutRule.equipmentSlot(EquipmentSlot.HEAD)::matches)) {
            layout = MenuLayout.createEquipment(eas);
        } else {
            layout = MenuLayout.createDefault(eas);
        }
        Menu menu = layout.createMenu(element.getType().getDisplayName(), player.locale(), collector.getButtons());
        player.openInventory(menu.getInventory());
    }
}
