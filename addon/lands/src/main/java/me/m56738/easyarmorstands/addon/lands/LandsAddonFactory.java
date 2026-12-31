package me.m56738.easyarmorstands.addon.lands;

import me.m56738.easyarmorstands.addon.api.Addon;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonContext;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonFactory;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class LandsAddonFactory implements PaperAddonFactory {
    @Override
    public String name() {
        return "Lands";
    }

    @Override
    public boolean isAvailable() {
        return PaperAddonFactory.isPluginEnabled("Lands")
                && PaperAddonFactory.hasClass("me.angeschossen.lands.api.LandsIntegration");
    }

    @Override
    public Class<?> permissions() {
        return LandsPermissions.class;
    }

    @Override
    public Addon create(PaperAddonContext context) {
        return new LandsAddon(context);
    }

    @Override
    public void configureDefaults(ConfigurationSection config) {
        config.set("flag.description", "Allow editing entities using EasyArmorStands");
        config.set("flag.display", true);
        config.set("flag.display-name", "Edit entities");
        config.set("flag.icon.type", "armor_stand");
        config.set("flag.icon.item-model", "");

        config.setComments("flag.description", List.of("Description of the role flag in the menu."));
        config.setComments("flag.display", List.of("Show the role flag in the menu."));
        config.setComments("flag.display-name", List.of("Name of the role flag in the menu."));
        config.setComments("flag.icon.type", List.of("Item type of the role flag in the menu."));
        config.setComments("flag.icon.item-model", List.of("Item model of the role flag in the menu (empty for none)."));
    }
}
