package me.m56738.easyarmorstands.command;

import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * A way to use a command, such as {@code snap angle [<value>]}.
 *
 * @param requirements The requirements of all involved nodes. Each of them lists alternatives.
 */
public record CommandUsage(String text, @Nullable Component description, Set<Set<String>> requirements) {
    private static final String NAME_PLACEHOLDER = "\0";

    /**
     * Finds all usages of a command.
     *
     * @param filter          Nodes whose requirement doesn't match are skipped, including their children.
     * @param alternatives    Returns the alternatives of a requirement, or null to ignore it.
     */
    public static <S> List<CommandUsage> find(CommandDefinition<S> definition, Predicate<Predicate<S>> filter,
                                              Function<Predicate<S>, @Nullable Set<String>> alternatives) {
        LiteralCommandNode<S> node = definition.create().build();
        if (!filter.test(node.getRequirement())) {
            return List.of();
        }
        return new Finder<>(filter, alternatives).find(node, node.getLiteral(), definition.description(), Set.of());
    }

    private record Finder<S>(Predicate<Predicate<S>> filter, Function<Predicate<S>, @Nullable Set<String>> alternatives) {
        List<CommandUsage> find(CommandNode<S> node, String name, @Nullable Component parentDescription, Set<Set<String>> parentRequirements) {
            Set<Set<String>> requirements = new LinkedHashSet<>(parentRequirements);
            addRequirement(requirements, node.getRequirement());

            Component description = node.getCommand() instanceof Subcommand<S> command
                    ? command.description() : parentDescription;

            if (node.getRedirect() != null) {
                return List.of(new CommandUsage(name + " ...", description, requirements));
            }

            List<CommandUsage> children = findChildren(node, description, requirements);
            List<CommandUsage> result = new ArrayList<>();
            Set<Set<String>> commandRequirements = new LinkedHashSet<>(requirements);
            boolean executable = node.getCommand() != null;
            if (node.getCommand() instanceof Subcommand<S> command) {
                executable = filter.test(command.requirement());
                addRequirement(commandRequirements, command.requirement());
            }
            if (executable) {
                if (children.size() == 1
                        && children.getFirst().requirements().equals(commandRequirements)
                        && Objects.equals(children.getFirst().description(), description)) {
                    return List.of(new CommandUsage(name + " [" + children.getFirst().text() + "]", description, commandRequirements));
                }
                result.add(new CommandUsage(name, description, commandRequirements));
            }
            for (CommandUsage child : children) {
                result.add(new CommandUsage(name + " " + child.text(), child.description(), child.requirements()));
            }
            return result;
        }

        private void addRequirement(Set<Set<String>> requirements, Predicate<S> requirement) {
            Set<String> names = alternatives.apply(requirement);
            if (names != null) {
                requirements.add(names);
            }
        }

        private List<CommandUsage> findChildren(CommandNode<S> node, @Nullable Component description, Set<Set<String>> requirements) {
            // Nodes which behave the same are combined, such as the axes of /eas scale
            Map<List<CommandUsage>, List<String>> groups = new LinkedHashMap<>();
            for (CommandNode<S> child : node.getChildren()) {
                if (filter.test(child.getRequirement())) {
                    String name = child instanceof LiteralCommandNode ? child.getName() : "<" + child.getName() + ">";
                    groups.computeIfAbsent(find(child, NAME_PLACEHOLDER, description, requirements), _ -> new ArrayList<>()).add(name);
                }
            }

            List<CommandUsage> result = new ArrayList<>();
            groups.forEach((usages, names) -> {
                String name = names.size() == 1 ? names.getFirst() : "(" + String.join("|", names) + ")";
                for (CommandUsage usage : usages) {
                    result.add(new CommandUsage(usage.text().replace(NAME_PLACEHOLDER, name), usage.description(), usage.requirements()));
                }
            });
            return result;
        }
    }
}
