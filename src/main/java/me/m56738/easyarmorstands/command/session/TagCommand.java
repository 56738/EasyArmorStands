package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.EntityElementResolver;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.permission.PropertyPermissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.reference.Reference;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

import static me.m56738.easyarmorstands.command.Subcommand.subcommand;

public class TagCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SessionCommandHelper<S> helper;
    private final Reference<ElementAccessChecker> accessChecker;
    private final Reference<EntityElementResolver> entityElementResolver;
    private final EntitySelectionHandler<S> selectionHandler;

    public TagCommand(CommandAdapter<S> adapter, SessionCommandHelper<S> helper, Reference<ElementAccessChecker> accessChecker, Reference<EntityElementResolver> entityElementResolver, EntitySelectionHandler<S> selectionHandler) {
        this.adapter = adapter;
        this.helper = helper;
        this.accessChecker = accessChecker;
        this.entityElementResolver = entityElementResolver;
        this.selectionHandler = selectionHandler;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("tag")
                .requires(adapter.anyPermission(PropertyPermissions.TAGS, Permissions.SELECT_TAG))
                .then(adapter.literal("add")
                        .requires(adapter.permission(PropertyPermissions.TAGS))
                        .then(adapter.wordArgument("value")
                                .executes(subcommand("easyarmorstands.command.description.tag.add", this::add))))
                .then(adapter.literal("remove")
                        .requires(adapter.permission(PropertyPermissions.TAGS))
                        .then(adapter.wordArgument("value")
                                .suggests(adapter.suggestions(this::suggestSelectionTags))
                                .executes(subcommand("easyarmorstands.command.description.tag.remove", this::remove))))
                .then(adapter.literal("list")
                        .requires(adapter.permission(PropertyPermissions.TAGS))
                        .executes(subcommand("easyarmorstands.command.description.tag.list", this::list)))
                .then(adapter.literal("select")
                        .requires(adapter.permission(Permissions.SELECT_TAG))
                        .then(adapter.wordArgument("value")
                                .suggests(adapter.suggestions(this::suggestDiscoverableTags))
                                .executes(subcommand("easyarmorstands.command.description.tag.select", this::select))));
    }

    private int add(CommandContext<S> context) throws CommandSyntaxException {
        String tag = adapter.getString(context, "value");
        return changeTags(context, tags -> tags.add(tag),
                Message.component("easyarmorstands.change.add-tag", Component.text(tag, NamedTextColor.WHITE)),
                Message.error("easyarmorstands.error.cannot-add-tag"));
    }

    private int remove(CommandContext<S> context) throws CommandSyntaxException {
        String tag = adapter.getString(context, "value");
        return changeTags(context, tags -> tags.remove(tag),
                Message.component("easyarmorstands.change.remove-tag", Component.text(tag, NamedTextColor.WHITE)),
                Message.error("easyarmorstands.error.cannot-remove-tag"));
    }

    /**
     * Changes the tags of all selected elements.
     *
     * @param change      Modifies the tags of an element. Returns false if there is nothing to change, which is not a failure.
     * @param description The description for the history and the success message.
     * @param nothing     The error message if there was nothing to change in any element.
     */
    private int changeTags(CommandContext<S> context, Predicate<Set<String>> change, Component description, Component nothing) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        Map<Property<Set<String>>, Set<String>> changes = new LinkedHashMap<>();
        for (Element element : helper.selection(source).elements()) {
            Property<Set<String>> property = element.getProperties().getOrNull(EntityPropertyTypes.TAGS);
            if (property != null) {
                Set<String> tags = new TreeSet<>(property.getValue());
                if (change.test(tags)) {
                    changes.put(property, tags);
                }
            }
        }
        if (changes.isEmpty()) {
            source.sendMessage(nothing);
            return 0;
        }
        helper.performChange(source, writer -> {
            for (Map.Entry<Property<Set<String>>, Set<String>> entry : changes.entrySet()) {
                writer.set(entry.getKey(), entry.getValue());
            }
        }, description);
        return changes.size();
    }

    private int list(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        Set<String> tags = getSelectionTags(helper.selection(source));
        if (tags.isEmpty()) {
            source.sendMessage(Message.warning("easyarmorstands.warning.tags-empty"));
            return 0;
        }

        source.sendMessage(Message.title("easyarmorstands.title.tags"));
        for (String tag : tags) {
            source.sendMessage(Component.text()
                    .content("* ")
                    .color(NamedTextColor.GRAY)
                    .append(Component.text(tag)));
        }
        return tags.size();
    }

    private int select(CommandContext<S> context) throws CommandSyntaxException {
        PlatformPlayer player = adapter.requireExecutorPlayer(adapter.getSource(context));
        String tag = adapter.getString(context, "value");
        List<PlatformEntity> entities = new ArrayList<>();
        for (PlatformEntity entity : player.world().getEntities()) {
            if (entity.getScoreboardTags().contains(tag)) {
                entities.add(entity);
            }
        }
        return selectionHandler.select(context, entities);
    }

    private CompletableFuture<Suggestions> suggestDiscoverableTags(S source, CommandContext<?> context, SuggestionsBuilder builder) {
        PlatformPlayer player = adapter.mapSource(source).executorPlayer();
        if (player == null || !accessChecker.isValid() || !entityElementResolver.isValid()) {
            return builder.buildFuture();
        }
        ElementAccessChecker accessChecker = this.accessChecker.get();
        EntityElementResolver entityElementResolver = this.entityElementResolver.get();
        Set<String> tags = new TreeSet<>();
        for (PlatformEntity entity : player.world().getEntities()) {
            Set<String> entityTags = entity.getScoreboardTags();
            if (!tags.containsAll(entityTags)) {
                Element element = entityElementResolver.resolve(entity);
                if (element != null && accessChecker.canDiscover(player, element)) {
                    tags.addAll(entityTags);
                }
            }
        }
        for (String tag : tags) {
            if (tag.startsWith(builder.getRemaining())) {
                builder.suggest(tag);
            }
        }
        return builder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestSelectionTags(S source, CommandContext<?> context, SuggestionsBuilder builder) {
        ElementSelection selection;
        try {
            selection = helper.selection(adapter.mapSource(source));
        } catch (CommandSyntaxException e) {
            return builder.buildFuture();
        }
        for (String tag : getSelectionTags(selection)) {
            if (tag.startsWith(builder.getRemaining())) {
                builder.suggest(tag);
            }
        }
        return builder.buildFuture();
    }

    private Set<String> getSelectionTags(ElementSelection selection) {
        Set<String> tags = new TreeSet<>();
        for (Element element : selection.elements()) {
            Property<Set<String>> property = element.getProperties().getOrNull(EntityPropertyTypes.TAGS);
            if (property != null) {
                tags.addAll(property.getValue());
            }
        }
        return tags;
    }
}
