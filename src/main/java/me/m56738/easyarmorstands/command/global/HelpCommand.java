package me.m56738.easyarmorstands.command.global;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import me.m56738.easyarmorstands.command.CommandBuilder;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.CommandUsage;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;

import static me.m56738.easyarmorstands.command.Subcommand.subcommand;

public class HelpCommand<S> implements CommandDefinition<S> {
    private static final String PREFIX = "/eas ";
    private static final Pattern ARGUMENTS = Pattern.compile("([\\[(<]|\\.\\.\\.).*");

    private final CommandAdapter<S> adapter;
    private final CommandBuilder<S> commands;

    public HelpCommand(CommandAdapter<S> adapter, CommandBuilder<S> commands) {
        this.adapter = adapter;
        this.commands = commands;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("help")
                .requires(adapter.anyPermissionUnrestricted(Permissions.HELP))
                .executes(this::showCommands)
                .then(adapter.wordArgument("command")
                        .suggests(adapter.suggestions(this::suggestCommands))
                        .executes(subcommand("easyarmorstands.command.description.help.command", this::showCommand)));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.help");
    }

    private int showCommands(CommandContext<S> context) {
        CommandSource source = adapter.getSource(context);
        Map<String, List<CommandUsage>> usages = getUsages(context.getSource());
        List<Component> names = new ArrayList<>();
        usages.forEach((name, commandUsages) -> names.add(Component.text(name, NamedTextColor.WHITE)
                .hoverEvent(Component.join(JoinConfiguration.newlines(), commandUsages.stream().map(this::describe).toList()))
                .clickEvent(ClickEvent.runCommand(PREFIX + "help " + name))));
        source.sendMessage(Message.title("easyarmorstands.title.commands"));
        source.sendMessage(Component.join(JoinConfiguration.commas(true), names).colorIfAbsent(NamedTextColor.GRAY));
        source.sendMessage(Message.hint("easyarmorstands.hint.command-help", Component.text(PREFIX + "help <command>")));
        return names.size();
    }

    private int showCommand(CommandContext<S> context) {
        CommandSource source = adapter.getSource(context);
        String name = adapter.getString(context, "command");
        List<CommandUsage> usages = getUsages(context.getSource()).get(name);
        if (usages == null) {
            source.sendMessage(Message.error("easyarmorstands.error.unknown-command", Component.text(name)));
            return 0;
        }
        for (CommandUsage usage : usages) {
            source.sendMessage(describe(usage)
                    .clickEvent(ClickEvent.suggestCommand(PREFIX + ARGUMENTS.matcher(usage.text()).replaceFirst(""))));
        }
        return usages.size();
    }

    private Component describe(CommandUsage usage) {
        Component component = Component.text(PREFIX + usage.text(), NamedTextColor.WHITE);
        if (usage.description() != null) {
            component = component.append(Component.text(": ", NamedTextColor.GRAY))
                    .append(usage.description().colorIfAbsent(NamedTextColor.GRAY));
        }
        return component;
    }

    private CompletableFuture<Suggestions> suggestCommands(S source, CommandContext<?> context, SuggestionsBuilder builder) {
        for (String name : getUsages(source).keySet()) {
            if (name.startsWith(builder.getRemainingLowerCase())) {
                builder.suggest(name);
            }
        }
        return builder.buildFuture();
    }

    /**
     * Returns the usages of all commands which are available to the source, by command name.
     */
    private Map<String, List<CommandUsage>> getUsages(S source) {
        Map<String, List<CommandUsage>> result = new TreeMap<>();
        for (CommandDefinition<S> command : commands.definitions()) {
            List<CommandUsage> usages = CommandUsage.find(command, requirement -> requirement.test(source), _ -> null);
            if (!usages.isEmpty()) {
                result.put(command.create().getLiteral(), usages);
            }
        }
        return result;
    }
}
