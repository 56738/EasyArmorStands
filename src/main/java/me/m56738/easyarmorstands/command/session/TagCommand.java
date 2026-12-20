package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import me.m56738.easyarmorstands.api.element.EditableElement;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.EntityElementResolver;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.ElementSelection;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.Entity;
import me.m56738.easyarmorstands.platform.entity.Player;
import me.m56738.easyarmorstands.platform.reference.Reference;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;

public class TagCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;
    private final Reference<ElementAccessChecker> accessChecker;
    private final Reference<EntityElementResolver> entityElementResolver;
    private final EntityGroupSelector<S> groupSelector;

    public TagCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver, Reference<ElementAccessChecker> accessChecker, Reference<EntityElementResolver> entityElementResolver, EntityGroupSelector<S> groupSelector) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
        this.accessChecker = accessChecker;
        this.entityElementResolver = entityElementResolver;
        this.groupSelector = groupSelector;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("tag")
                .then(LiteralArgumentBuilder.<S>literal("add")
                        .requires(selectionResolver.propertyPermission(EntityPropertyTypes.TAGS))
                        .then(RequiredArgumentBuilder.<S, String>argument("value", StringArgumentType.word())
                                .executes(this::add)))
                .then(LiteralArgumentBuilder.<S>literal("remove")
                        .requires(selectionResolver.propertyPermission(EntityPropertyTypes.TAGS))
                        .then(RequiredArgumentBuilder.<S, String>argument("value", StringArgumentType.word())
                                .suggests(this::suggestSelectionTags)
                                .executes(this::remove)))
                .then(LiteralArgumentBuilder.<S>literal("list")
                        .requires(selectionResolver.propertyPermission(EntityPropertyTypes.TAGS))
                        .executes(this::list))
                .then(LiteralArgumentBuilder.<S>literal("select")
                        .requires(adapter.permission(Permissions.SELECT_TAG))
                        .then(RequiredArgumentBuilder.<S, String>argument("value", StringArgumentType.word())
                                .suggests(this::suggestDiscoverableTags)
                                .executes(this::select)));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.tag.list");
    }

    private int add(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        String tag = StringArgumentType.getString(context, "value");
        ElementSelection selection = selectionResolver.selection(context);
        List<PropertyContainer> changed = new ArrayList<>();
        for (Element element : selection.elements()) {
            PropertyContainer properties = selectionResolver.properties(context, element);
            Property<Set<String>> property = properties.getOrNull(EntityPropertyTypes.TAGS);
            if (property != null) {
                Set<String> tags = new TreeSet<>(property.getValue());
                if (tags.add(tag)) {
                    if (property.setValue(tags)) {
                        changed.add(properties);
                    }
                }
            }
        }

        for (PropertyContainer properties : changed) {
            properties.commit(Message.component("easyarmorstands.history.added-tag", Component.text(tag, NamedTextColor.WHITE)));
        }

        if (!changed.isEmpty()) {
            source.sendMessage(Message.success("easyarmorstands.success.added-tag", Component.text(tag, NamedTextColor.WHITE)));
            return changed.size();
        } else {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-add-tag"));
            return 0;
        }
    }

    private int remove(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        String tag = StringArgumentType.getString(context, "value");
        ElementSelection selection = selectionResolver.selection(context);
        List<PropertyContainer> changed = new ArrayList<>();
        for (Element element : selection.elements()) {
            PropertyContainer properties = selectionResolver.properties(context, element);
            Property<Set<String>> property = properties.getOrNull(EntityPropertyTypes.TAGS);
            if (property != null) {
                Set<String> tags = new TreeSet<>(property.getValue());
                if (tags.remove(tag)) {
                    if (property.setValue(tags)) {
                        changed.add(properties);
                    }
                }
            }
        }

        for (PropertyContainer properties : changed) {
            properties.commit(Message.component("easyarmorstands.history.removed-tag", Component.text(tag, NamedTextColor.WHITE)));
        }

        if (!changed.isEmpty()) {
            source.sendMessage(Message.success("easyarmorstands.success.removed-tag", Component.text(tag, NamedTextColor.WHITE)));
            return changed.size();
        } else {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-remove-tag"));
            return 0;
        }
    }

    private int list(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        Set<String> tags = getSelectionTags(selectionResolver.selection(context));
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
        Player player = adapter.requireExecutorPlayer(adapter.mapSource(context.getSource()));
        String tag = StringArgumentType.getString(context, "value");
        List<Entity> entities = new ArrayList<>();
        for (Entity entity : player.world().getEntities()) {
            if (entity.getScoreboardTags().contains(tag)) {
                entities.add(entity);
            }
        }
        return groupSelector.select(context, entities);
    }

    private CompletableFuture<Suggestions> suggestDiscoverableTags(CommandContext<S> context, SuggestionsBuilder builder) {
        Player player = adapter.mapSource(context.getSource()).executorPlayer();
        if (player == null || !accessChecker.isValid() || !entityElementResolver.isValid()) {
            return builder.buildFuture();
        }
        ElementAccessChecker accessChecker = this.accessChecker.get();
        EntityElementResolver entityElementResolver = this.entityElementResolver.get();
        Set<String> tags = new TreeSet<>();
        for (Entity entity : player.world().getEntities()) {
            Set<String> entityTags = entity.getScoreboardTags();
            if (!tags.containsAll(entityTags)) {
                Element element = entityElementResolver.resolve(entity);
                if (element instanceof EditableElement editableElement) {
                    if (accessChecker.canDiscover(player, editableElement)) {
                        tags.addAll(entityTags);
                    }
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

    private CompletableFuture<Suggestions> suggestSelectionTags(CommandContext<S> context, SuggestionsBuilder builder) {
        ElementSelection selection;
        try {
            selection = selectionResolver.selection(context);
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
