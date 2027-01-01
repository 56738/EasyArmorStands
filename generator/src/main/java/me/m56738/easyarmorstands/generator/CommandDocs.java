package me.m56738.easyarmorstands.generator;

import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.command.CommandBuilder;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.CommandUsage;
import me.m56738.easyarmorstands.command.session.SessionCommandHelper;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandRegistrar;
import me.m56738.easyarmorstands.platform.command.VanillaCommand;
import me.m56738.easyarmorstands.platform.reference.Holder;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public final class CommandDocs {
    private final Messages messages;

    CommandDocs(Messages messages) {
        this.messages = messages;
    }

    /**
     * Returns the commands which exist on all platforms.
     */
    public static List<CommandDefinition<Object>> commonCommands() {
        return createCommands((_, _, _, _) -> {
        });
    }

    /**
     * Returns the common commands, followed by the commands registered by the platform.
     */
    public static <S> List<CommandDefinition<S>> createCommands(PlatformCommands<S> platformCommands) {
        Holder<EasyArmorStandsCommon> holder = new Holder<>();
        CommandAdapter<S> adapter = new DocsCommandAdapter<>();
        return EasyArmorStandsCommon.createCommands(new DocsCommandRegistrar<>(), adapter, holder,
                (builder, helper) -> platformCommands.register(builder, adapter, helper, holder)).definitions();
    }

    <S> MarkdownTable generate(List<CommandDefinition<S>> commands) {
        List<CommandDefinition<S>> sortedCommands = new ArrayList<>(commands);
        sortedCommands.sort(Comparator.comparing(command -> command.create().getLiteral()));

        MarkdownTable table = new MarkdownTable("Command", "Description", "Permission");
        for (CommandDefinition<S> command : sortedCommands) {
            List<CommandUsage> usages = CommandUsage.find(command, _ -> true, CommandDocs::getAlternatives);
            for (CommandUsage usage : usages) {
                if (usage.requirements().isEmpty()) {
                    throw new GeneratorException("No permission: /eas " + usage.text());
                }
                if (usage.description() == null) {
                    throw new GeneratorException("No description: /eas " + usage.text());
                }
                table.row(MarkdownTable.code("/eas " + usage.text()), messages.get(usage.description()), formatRequirements(usage, usages));
            }
        }
        return table;
    }

    private static String formatRequirements(CommandUsage usage, List<CommandUsage> usages) {
        Set<Set<String>> requirements = usage.requirements();
        return requirements.stream()
                .filter(requirement -> requirements.stream().noneMatch(other -> isImplied(requirement, other)))
                .map(alternatives -> formatAlternatives(usage, alternatives, usages))
                .collect(Collectors.joining(", "));
    }

    /**
     * Only lists the first alternative. The other ones have to be required by subcommands, which are listed separately.
     */
    private static String formatAlternatives(CommandUsage usage, Set<String> alternatives, List<CommandUsage> usages) {
        Iterator<String> iterator = alternatives.iterator();
        String first = iterator.next();
        if (!iterator.hasNext()) {
            return first;
        }
        while (iterator.hasNext()) {
            String alternative = iterator.next();
            if (usages.stream().noneMatch(other -> other.requirements().contains(Set.of(alternative)))) {
                throw new GeneratorException("No subcommand of /eas " + usage.text() + " requires " + alternative);
            }
        }
        return first + " or subcommands";
    }

    private static boolean isImplied(Set<String> requirement, Set<String> other) {
        return !requirement.equals(other) && requirement.containsAll(other);
    }

    private static <S> @Nullable Set<String> getAlternatives(Predicate<S> requirement) {
        return requirement instanceof CommandRequirement<S> commandRequirement ? commandRequirement.alternatives() : null;
    }

    @FunctionalInterface
    public interface PlatformCommands<S> {
        void register(CommandBuilder<S> builder, CommandAdapter<S> adapter, SessionCommandHelper<S> helper, Holder<EasyArmorStandsCommon> holder);
    }

    private static class DocsCommandRegistrar<S> implements CommandRegistrar<S> {
        @Override
        public void register(LiteralCommandNode<S> node) {
        }

        @Override
        public VanillaCommand<S> findVanillaCommand(String name) {
            return new VanillaCommand<>(new RootCommandNode<>(), new CommandRequirement<>(Set.of("Same as `/" + name + "`")));
        }
    }
}
