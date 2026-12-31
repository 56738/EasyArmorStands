package me.m56738.easyarmorstands.addon.clothconfig;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.m56738.easyarmorstands.config.EasConfigStore;
import net.fabricmc.loader.api.FabricLoader;

import java.util.Map;

public class ClothConfigModMenuApi implements ModMenuApi {
    private static final String CLOTH_CONFIG_MOD_ID = "cloth-config";

    @Override
    public Map<String, ConfigScreenFactory<?>> getProvidedConfigScreenFactories() {
        if (FabricLoader.getInstance().isModLoaded(CLOTH_CONFIG_MOD_ID) && EasConfigStore.Holder.get() != null) {
            return Map.of("easyarmorstands", ClothConfigScreen::create);
        }
        return Map.of();
    }
}
