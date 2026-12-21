package me.m56738.easyarmorstands.addon.headdatabase;

import me.m56738.easyarmorstands.api.EasyArmorStands;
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

public class HeadDatabaseButton implements MenuButton {
    private static final Key KEY = EasyArmorStands.key("headdatabase");

    private final Plugin plugin;
    private final EasyArmorStandsPaper eas;

    public HeadDatabaseButton(Plugin plugin, EasyArmorStandsPaper eas) {
        this.plugin = plugin;
        this.eas = eas;
    }

    @Override
    public Key key() {
        return KEY;
    }

    @SuppressWarnings("UnstableApiUsage")
    @Override
    public MenuIcon getIcon() {
        return MenuIcon.of(eas.getAdapter().fromNative(ItemType.PLAYER_HEAD.createItemStack()));
    }

    @Override
    public MenuButtonCategory getCategory() {
        return MenuButtonCategory.HEADER;
    }

    @Override
    public Component getName() {
        return Component.translatable("easyarmorstands.menu.headdb.open");
    }

    @Override
    public List<Component> getDescription() {
        return List.of(Component.translatable("easyarmorstands.menu.headdb.description"));
    }

    @Override
    public void onClick(MenuClickContext context) {
        if (!context.isLeftClick()) {
            return;
        }
        Player player = eas.getAdapter().toNative(context.getPlayer());
        Bukkit.getScheduler().runTask(plugin, () -> {
            player.setItemOnCursor(null);
            player.performCommand("headdb");
        });
    }
}
