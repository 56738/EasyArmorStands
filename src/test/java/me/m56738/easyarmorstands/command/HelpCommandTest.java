package me.m56738.easyarmorstands.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import me.m56738.easyarmorstands.command.global.GiveCommand;
import me.m56738.easyarmorstands.command.global.HelpCommand;
import me.m56738.easyarmorstands.config.EasConfig;
import me.m56738.easyarmorstands.message.MessageManager;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.command.CommandSuggestionProvider;
import me.m56738.easyarmorstands.platform.reference.Holder;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Set;

import static me.m56738.easyarmorstands.command.Subcommand.subcommand;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class HelpCommandTest {
    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.builder()
            .flattener(ComponentFlattener.builder()
                    .mapper(TextComponent.class, TextComponent::content)
                    .mapper(TranslatableComponent.class, TranslatableComponent::key)
                    .build())
            .build();

    private final CommandSource source = mock();
    private final CommandDispatcher<CommandSource> dispatcher = new CommandDispatcher<>();

    @BeforeEach
    void setUp() {
        new MessageManager().load(new EasConfig());

        CommandAdapter<CommandSource> adapter = mock(CALLS_REAL_METHODS);
        doAnswer(i -> i.getArgument(0)).when(adapter).mapSource(any());
        doAnswer(i -> RequiredArgumentBuilder.argument(i.getArgument(0), StringArgumentType.word()))
                .when(adapter).wordArgument(anyString());
        doAnswer(i -> StringArgumentType.getString(i.getArgument(0), i.getArgument(1)))
                .when(adapter).getString(any(), anyString());
        doAnswer(i -> {
            CommandSuggestionProvider<CommandSource> provider = i.getArgument(0);
            return (SuggestionProvider<CommandSource>) (context, builder) -> provider.getSuggestions(context.getSource(), context, builder);
        }).when(adapter).suggestions(any());
        doAnswer(i -> RequiredArgumentBuilder.argument(i.getArgument(0), StringArgumentType.word()))
                .when(adapter).playersArgument(anyString());

        CommandBuilder<CommandSource> builder = new CommandBuilder<>(adapter.literal("eas"));
        builder.register(new HelpCommand<>(adapter, builder));
        builder.register(new TestCommand(adapter));
        builder.register(new GroupCommand(adapter));
        builder.register(new GiveCommand<>(adapter, new Holder<>(), new Holder<>()));
        dispatcher.getRoot().addChild(builder.build());
    }

    private record TestCommand(CommandAdapter<CommandSource> adapter) implements CommandDefinition<CommandSource> {
        @Override
        public LiteralArgumentBuilder<CommandSource> create() {
            return adapter.literal("test")
                    .then(adapter.literal("edit")
                            .requires(adapter.permission("edit"))
                            .executes(subcommand("description.edit", _ -> 1))
                            .then(adapter.wordArgument("value").executes(_ -> 1)))
                    .then(adapter.literal("a").requires(adapter.permission("view")).executes(subcommand("description.view", _ -> 1)))
                    .then(adapter.literal("b").requires(adapter.permission("view")).executes(subcommand("description.view", _ -> 1)));
        }
    }

    private record GroupCommand(CommandAdapter<CommandSource> adapter) implements CommandDefinition<CommandSource> {
        @Override
        public LiteralArgumentBuilder<CommandSource> create() {
            return adapter.literal("group")
                    .requires(adapter.anyPermission("self", "other"))
                    .executes(subcommand("description.self", adapter.permission("self"), _ -> 1))
                    .then(adapter.literal("other")
                            .requires(adapter.permission("other"))
                            .executes(subcommand("description.other", _ -> 1)));
        }
    }

    private void grant(String... permissions) {
        Set<String> granted = Set.of(permissions);
        when(source.hasPermission(anyString())).thenAnswer(i -> granted.contains(i.<String>getArgument(0)));
    }

    private List<Component> run(String command) throws Exception {
        dispatcher.execute(command, source);
        ArgumentCaptor<Component> messages = ArgumentCaptor.forClass(Component.class);
        verify(source, atLeast(1)).sendMessage(messages.capture());
        return messages.getAllValues();
    }

    private List<String> suggest(String command) {
        return dispatcher.getCompletionSuggestions(dispatcher.parse(command, source)).join()
                .getList().stream().map(Suggestion::getText).toList();
    }

    @Test
    void listsAvailableCommands() throws Exception {
        grant(Permissions.HELP, "view");
        assertEquals("help, test", PLAIN.serialize(run("eas help").get(1)));
        assertEquals(List.of("help", "test"), suggest("eas help "));
    }

    @Test
    void hidesUnavailableCommands() throws Exception {
        grant(Permissions.HELP);
        assertEquals(List.of("help"), suggest("eas help "));
        assertEquals("help", PLAIN.serialize(run("eas help").get(1)));
    }

    @Test
    void showsAvailableUsages() throws Exception {
        grant(Permissions.HELP, "view", "edit");
        List<Component> messages = run("eas help test");
        assertEquals(List.of(
                "/eas test edit [<value>]: description.edit",
                "/eas test (a|b): description.view"), messages.stream().map(PLAIN::serialize).toList());
        assertEquals(ClickEvent.suggestCommand("/eas test edit "), messages.getFirst().clickEvent());
    }

    @Test
    void hidesUnavailableUsages() throws Exception {
        grant(Permissions.HELP, "view");
        assertEquals(List.of(
                "/eas test (a|b): description.view"), run("eas help test").stream().map(PLAIN::serialize).toList());
    }

    @Test
    void subcommandOnlyRequiresItsOwnPermission() throws Exception {
        grant(Permissions.HELP, "other");
        assertEquals(List.of(
                "/eas group other: description.other"), run("eas help group").stream().map(PLAIN::serialize).toList());
        assertEquals(1, dispatcher.execute("eas group other", source));
        assertThrows(CommandSyntaxException.class, () -> dispatcher.execute("eas group", source));
    }

    @Test
    void parentDoesNotGrantSubcommand() throws Exception {
        grant(Permissions.HELP, "self");
        assertEquals(1, dispatcher.execute("eas group", source));
        assertThrows(CommandSyntaxException.class, () -> dispatcher.execute("eas group other", source));
    }

    @Test
    void givingToOthersDoesNotAllowGivingToSelf() throws Exception {
        grant(Permissions.HELP, Permissions.GIVE_OTHER);
        assertEquals(List.of(
                "/eas give <player>: easyarmorstands.command.description.give.other"), run("eas help give").stream().map(PLAIN::serialize).toList());
        CommandSyntaxException e = assertThrows(CommandSyntaxException.class, () -> dispatcher.execute("eas give", source));
        assertEquals(CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand(), e.getType());
    }

    @Test
    void rejectsUnavailableCommand() throws Exception {
        grant(Permissions.HELP);
        assertEquals("easyarmorstands.error.unknown-command", PLAIN.serialize(run("eas help test").getFirst()));
    }
}
