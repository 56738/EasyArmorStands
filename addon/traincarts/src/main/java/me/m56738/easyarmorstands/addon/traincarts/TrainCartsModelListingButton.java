package me.m56738.easyarmorstands.addon.traincarts;

import com.bergerkiller.bukkit.tc.TrainCarts;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.MenuElement;
import me.m56738.easyarmorstands.api.menu.button.MenuButton;
import me.m56738.easyarmorstands.api.menu.button.MenuButtonCategory;
import me.m56738.easyarmorstands.api.menu.button.MenuIcon;
import me.m56738.easyarmorstands.api.menu.click.MenuClickContext;
import me.m56738.easyarmorstands.paper.api.EasyArmorStandsPaper;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemType;
import org.bukkit.plugin.Plugin;

import java.util.List;

public class TrainCartsModelListingButton implements MenuButton {
    public static final Key KEY = Key.key("easyarmorstands", "traincarts/model_browser");

    private final Plugin plugin;
    private final EasyArmorStandsPaper eas;
    private final Element element;

    public TrainCartsModelListingButton(Plugin plugin, EasyArmorStandsPaper eas, Element element) {
        this.plugin = plugin;
        this.eas = eas;
        this.element = element;
    }

    @Override
    public Key key() {
        return KEY;
    }

    @SuppressWarnings("UnstableApiUsage")
    @Override
    public MenuIcon getIcon() {
        return MenuIcon.of(eas.getAdapter().fromNative(ItemType.BOOK.createItemStack()));
    }

    @Override
    public MenuButtonCategory getCategory() {
        return MenuButtonCategory.HEADER;
    }

    @Override
    public Component getName() {
        return Component.translatable("easyarmorstands.menu.traincarts.model-browser.open");
    }

    @Override
    public List<Component> getDescription() {
        return List.of(Component.translatable("easyarmorstands.menu.traincarts.model-browser.description"));
    }

    @Override
    public void onClick(MenuClickContext context) {
        if (!context.isLeftClick()) {
            return;
        }
        Player player = eas.getAdapter().toNative(context.getPlayer());
        Bukkit.getScheduler().runTask(plugin, () -> {
            player.setItemOnCursor(null);
            TrainCarts.plugin.getModelListing().buildDialog(player, plugin)
                    .cancelOnRootRightClick()
                    .show()
                    .thenAccept(result -> {
                        if (element instanceof MenuElement menuElement) {
                            if (result.cancelledWithRootRightClick()) {
                                menuElement.openMenu(context.getPlayer());
                            } else if (result.success()) {
                                menuElement.openMenu(context.getPlayer());
                                player.setItemOnCursor(result.selectedItem());
                            }
                        }
                    });
        });
    }
}
