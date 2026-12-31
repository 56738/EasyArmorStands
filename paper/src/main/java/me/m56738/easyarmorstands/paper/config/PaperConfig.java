package me.m56738.easyarmorstands.paper.config;

import me.m56738.easyarmorstands.config.EasConfig;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;

public class PaperConfig {
    public EasConfig common = new EasConfig();
    public boolean allowNonPersistent = false;
    public boolean updateCheckEnabled = true;
    public ConfigurationSection integrations = new MemoryConfiguration();

    public ConfigurationSection integration(String name) {
        ConfigurationSection section = integrations.getConfigurationSection(name);
        return section != null ? section : new MemoryConfiguration();
    }
}
