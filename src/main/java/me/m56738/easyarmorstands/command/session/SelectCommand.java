package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.element.EditableElement;
import me.m56738.easyarmorstands.api.element.SelectableElement;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.group.Group;
import me.m56738.easyarmorstands.group.layer.GroupRootLayer;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.Entity;
import me.m56738.easyarmorstands.platform.entity.Player;
import me.m56738.easyarmorstands.platform.reference.Reference;
import net.kyori.adventure.text.Component;

import java.util.function.Predicate;

public class SelectCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;
    private final Reference<EasyArmorStandsCommon> common;

    public SelectCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver, Reference<EasyArmorStandsCommon> common) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
        this.common = common;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("select")
                .requires(adapter.permission(Permissions.SELECT))
                .then(adapter.entitiesArgument("entities")
                        .executes(this::run));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.select");
    }

    private int run(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        Player player = adapter.requireExecutorPlayer(source);
        EasyArmorStandsCommon common = adapter.require(this.common);
        Session session = selectionResolver.session(context);
        return selectGroup(common, source, player, session, adapter.getEntities(context, "entities"), _ -> true);
    }

    static int selectGroup(EasyArmorStandsCommon common, CommandSource source, Player player, Session session, Iterable<Entity> entities, Predicate<Entity> filter) {
        ElementAccessChecker accessChecker = common.elementAccessChecker();
        Group group = new Group(session);
        for (Entity entity : entities) {
            if (!filter.test(entity)) {
                continue;
            }
            if (!(common.entityElementResolver().resolve(entity) instanceof EditableElement element)) {
                continue;
            }
            if (!accessChecker.canEdit(player, element)) {
                continue;
            }
            if (group.getMembers().size() >= common.getConfiguration().editor.selection.group.limit) {
                source.sendMessage(Message.error("easyarmorstands.error.group-too-big"));
                return 0;
            } else if (group.getMembers().size() == 1 && !player.hasPermission(Permissions.GROUP)) {
                source.sendMessage(Message.error("easyarmorstands.error.found-multiple-entities"));
                return 0;
            }
            group.addMember(element);
        }
        int size = group.getMembers().size();
        if (size > 1) {
            source.sendMessage(Message.success("easyarmorstands.success.entity-selected.multiple", Component.text(size)));
        } else if (size == 1) {
            source.sendMessage(Message.success("easyarmorstands.success.entity-selected"));
            EditableElement element = group.getMembers().iterator().next().getElement();
            if (element instanceof SelectableElement selectableElement) {
                Layer layer = selectableElement.createLayer(session);
                session.pushLayer(layer);
                return Command.SINGLE_SUCCESS;
            }
        } else {
            source.sendMessage(Message.error("easyarmorstands.error.entity-not-found"));
            return 0;
        }
        GroupRootLayer layer = new GroupRootLayer(group);
        session.pushLayer(layer);
        return size;
    }
}
