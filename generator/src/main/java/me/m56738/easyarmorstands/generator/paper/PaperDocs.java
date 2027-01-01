package me.m56738.easyarmorstands.generator.paper;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import me.m56738.easyarmorstands.addon.paper.api.PaperAddonFactory;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.generator.CommandDocs;
import me.m56738.easyarmorstands.generator.GeneratorException;
import me.m56738.easyarmorstands.generator.MarkdownTable;
import me.m56738.easyarmorstands.paper.Bootstrap;
import me.m56738.easyarmorstands.paper.config.PaperConfigLoader;
import me.m56738.easyarmorstands.permission.Permissions;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.bukkit.configuration.Configuration;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.TreeMap;

/**
 * Everything which only exists on Paper.
 */
public final class PaperDocs {
    private final List<PaperAddonFactory> addons = new ArrayList<>();

    public PaperDocs() {
        ServiceLoader.load(PaperAddonFactory.class).forEach(addons::add);
        addons.sort(Comparator.comparing(PaperAddonFactory::name));
    }

    public List<CommandDefinition<CommandSourceStack>> commands() {
        int commonCount = CommandDocs.commonCommands().size();
        List<CommandDefinition<CommandSourceStack>> commands = CommandDocs.createCommands(Bootstrap::registerPaperCommands);
        return commands.subList(commonCount, commands.size());
    }

    public MarkdownTable generateIntegrationPermissions() {
        MarkdownTable table = new MarkdownTable("Integration", "Permission", "Description");
        for (PaperAddonFactory addon : addons) {
            Class<?> type = addon.permissions();
            if (type == null) {
                continue;
            }
            Map<String, String> permissions = new TreeMap<>();
            Permissions.registerFields(type, (name, description, _) -> {
                if (description == null) {
                    throw new GeneratorException("Missing description: " + name);
                }
                permissions.put(name, description);
            });
            permissions.forEach((name, description) ->
                    table.row(addon.name(), MarkdownTable.code(name), description));
        }
        return table;
    }

    /**
     * @param commonOptions The paths of the options which exist on all platforms.
     */
    public MarkdownTable generateOptions(Set<String> commonOptions) {
        Configuration config = new PaperConfigLoader(
                Path.of(""), PaperDocs.class.getClassLoader(), ComponentLogger.logger(PaperDocs.class), "").createDefaults();
        MarkdownTable table = new MarkdownTable("Option", "Description", "Default");
        Set<String> options = new HashSet<>();
        for (String path : config.getKeys(true)) {
            if (config.isConfigurationSection(path) || commonOptions.contains(path)) {
                continue;
            }
            String option = getOptionName(config, path);
            if (!options.add(option)) {
                continue;
            }
            String description = String.join(" ", config.getComments(path));
            if (description.isEmpty()) {
                throw new GeneratorException("Missing description: " + path);
            }
            table.row(MarkdownTable.code(option), description, MarkdownTable.codeOrEmpty(String.valueOf(config.get(path))));
        }
        return table;
    }

    /**
     * Replaces the name of the integration with a placeholder if all integrations have the option.
     */
    private String getOptionName(Configuration config, String path) {
        for (PaperAddonFactory addon : addons) {
            String prefix = getIntegrationPrefix(addon.name());
            if (path.startsWith(prefix)) {
                String key = path.substring(prefix.length());
                if (addons.stream().allMatch(other -> config.contains(getIntegrationPrefix(other.name()) + key))) {
                    return getIntegrationPrefix("<name>") + key;
                }
            }
        }
        return path;
    }

    private static String getIntegrationPrefix(String name) {
        return PaperConfigLoader.INTEGRATIONS + "." + name + ".";
    }

    public String generateIntegrations() {
        StringBuilder builder = new StringBuilder();
        for (PaperAddonFactory addon : addons) {
            builder.append("* ").append(MarkdownTable.code(addon.name())).append('\n');
        }
        return builder.toString();
    }
}
