package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementSelectException;
import me.m56738.easyarmorstands.api.element.EntityElementResolver;
import me.m56738.easyarmorstands.api.property.PropertyContainerFactory;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.config.EasConfig;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.group.Group;
import me.m56738.easyarmorstands.group.layer.GroupRootLayer;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.reference.Reference;
import net.kyori.adventure.text.Component;

public class EntityGroupSelector<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;
    private final Reference<ElementAccessChecker> accessChecker;
    private final Reference<EntityElementResolver> entityElementResolver;
    private final Reference<EasConfig> config;
    private final Reference<PropertyContainerFactory> propertyContainerFactory;

    public EntityGroupSelector(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver, Reference<ElementAccessChecker> accessChecker, Reference<EntityElementResolver> entityElementResolver, Reference<EasConfig> config, Reference<PropertyContainerFactory> propertyContainerFactory) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
        this.accessChecker = accessChecker;
        this.entityElementResolver = entityElementResolver;
        this.config = config;
        this.propertyContainerFactory = propertyContainerFactory;
    }

    public int select(CommandContext<S> context, Iterable<PlatformEntity> entities) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PlatformPlayer player = adapter.requireExecutorPlayer(source);
        Session session = selectionResolver.session(source);
        ElementAccessChecker accessChecker = adapter.require(this.accessChecker);
        EntityElementResolver entityElementResolver = adapter.require(this.entityElementResolver);
        int limit = adapter.require(config).editor.selection.group.limit;
        Group group = new Group(adapter.require(propertyContainerFactory), session);
        Component error = null;
        for (PlatformEntity entity : entities) {
            Element element = entityElementResolver.resolve(entity);
            if (element == null) {
                continue;
            }
            try {
                accessChecker.checkEdit(player, element);
            } catch (ElementSelectException e) {
                error = e.getReason();
                continue;
            }
            if (group.getMembers().size() >= limit) {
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
            Element element = group.getMembers().iterator().next().getElement();
            session.pushLayer(element.createLayer(session));
            return Command.SINGLE_SUCCESS;
        } else if (error != null) {
            source.sendMessage(Message.error(error));
        } else {
            source.sendMessage(Message.error("easyarmorstands.error.entity-not-found"));
            return 0;
        }
        GroupRootLayer layer = new GroupRootLayer(group);
        session.pushLayer(layer);
        return size;
    }
}
