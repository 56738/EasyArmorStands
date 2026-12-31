package me.m56738.easyarmorstands.generator;

import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.command.CommandBuilder;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.DescribedCommand;
import me.m56738.easyarmorstands.command.session.SessionCommandHelper;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandRegistrar;
import me.m56738.easyarmorstands.platform.command.VanillaCommand;
import me.m56738.easyarmorstands.platform.reference.Holder;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class CommandDocs {
    private static final String NAME_PLACEHOLDER = "\0";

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
            LiteralCommandNode<S> node = command.create().build();
            for (Usage usage : getUsages(node, node.getLiteral(), command.description(), Set.of())) {
                if (usage.requirements().isEmpty()) {
                    throw new GeneratorException("No permission: /eas " + usage.text());
                }
                if (usage.description() == null) {
                    throw new GeneratorException("No description: /eas " + usage.text());
                }
                table.row(MarkdownTable.code("/eas " + usage.text()), messages.get(usage.description()), String.join(", ", usage.requirements()));
            }
        }
        return table;
    }

    private static <S> List<Usage> getUsages(CommandNode<S> node, String name, @Nullable Component parentDescription, Set<String> parentRequirements) {
        Set<String> requirements = new LinkedHashSet<>(parentRequirements);
        if (node.getRequirement() instanceof CommandRequirement<S> requirement) {
            requirements.add(requirement.text());
        }

        Component description = node.getCommand() instanceof DescribedCommand<S> command
                ? command.description() : parentDescription;

        if (node.getRedirect() != null) {
            return List.of(new Usage(name + " ...", description, requirements));
        }

        // Literals which behave the same are combined, such as the axes of /eas scale
        Map<List<Usage>, List<String>> groups = new LinkedHashMap<>();
        for (CommandNode<S> child : node.getChildren()) {
            String childName = child instanceof LiteralCommandNode ? child.getName() : "<" + child.getName() + ">";
            groups.computeIfAbsent(getUsages(child, NAME_PLACEHOLDER, description, requirements), _ -> new ArrayList<>()).add(childName);
        }

        List<Usage> children = new ArrayList<>();
        groups.forEach((usages, names) -> {
            String childName = names.size() == 1 ? names.getFirst() : "(" + String.join("|", names) + ")";
            for (Usage usage : usages) {
                children.add(new Usage(usage.text().replace(NAME_PLACEHOLDER, childName), usage.description(), usage.requirements()));
            }
        });

        List<Usage> result = new ArrayList<>();
        if (node.getCommand() != null) {
            if (children.size() == 1
                    && children.getFirst().requirements().equals(requirements)
                    && Objects.equals(children.getFirst().description(), description)) {
                return List.of(new Usage(name + " [" + children.getFirst().text() + "]", description, requirements));
            }
            result.add(new Usage(name, description, requirements));
        }
        for (Usage child : children) {
            result.add(new Usage(name + " " + child.text(), child.description(), child.requirements()));
        }
        return result;
    }

    @FunctionalInterface
    public interface PlatformCommands<S> {
        void register(CommandBuilder<S> builder, CommandAdapter<S> adapter, SessionCommandHelper<S> helper, Holder<EasyArmorStandsCommon> holder);
    }

    private record Usage(String text, @Nullable Component description, Set<String> requirements) {
    }

    private static class DocsCommandRegistrar<S> implements CommandRegistrar<S> {
        @Override
        public void register(LiteralCommandNode<S> node) {
        }

        @Override
        public VanillaCommand<S> findVanillaCommand(String name) {
            return new VanillaCommand<>(new RootCommandNode<>(), new CommandRequirement<>("Same as `/" + name + "`"));
        }
    }
}
