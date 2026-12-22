package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.layer.ElementSelectionLayer;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementSelectException;
import me.m56738.easyarmorstands.api.element.EntityElementResolver;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.config.EasConfig;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.reference.Reference;
import net.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.List;

public class EntitySelectionHandler<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;
    private final Reference<ElementAccessChecker> accessChecker;
    private final Reference<EntityElementResolver> entityElementResolver;
    private final Reference<EasConfig> config;

    public EntitySelectionHandler(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver, Reference<ElementAccessChecker> accessChecker, Reference<EntityElementResolver> entityElementResolver, Reference<EasConfig> config) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
        this.accessChecker = accessChecker;
        this.entityElementResolver = entityElementResolver;
        this.config = config;
    }

    public int select(CommandContext<S> context, Iterable<PlatformEntity> entities) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PlatformPlayer player = adapter.requireExecutorPlayer(source);
        Session session = selectionResolver.session(source);
        ElementAccessChecker accessChecker = adapter.require(this.accessChecker);
        EntityElementResolver entityElementResolver = adapter.require(this.entityElementResolver);
        int limit = adapter.require(config).editor.selection.multiple.limit;
        List<Element> elements = new ArrayList<>();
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
            if (elements.size() >= limit) {
                source.sendMessage(Message.error("easyarmorstands.error.too-many-selected"));
                return 0;
            } else if (elements.size() == 1 && !player.hasPermission(Permissions.EDIT_MULTIPLE)) {
                source.sendMessage(Message.error("easyarmorstands.error.found-multiple-entities"));
                return 0;
            }
            elements.add(element);
        }
        int size = elements.size();
        if (size == 0) {
            if (error != null) {
                source.sendMessage(Message.error(error));
            } else {
                source.sendMessage(Message.error("easyarmorstands.error.entity-not-found"));
            }
            return 0;
        }
        ElementSelectionLayer selectionLayer = session.findLayer(ElementSelectionLayer.class);
        if (selectionLayer == null) {
            throw adapter.createException(Component.translatable("easyarmorstands.error.not-using-editor"));
        }
        try {
            selectionLayer.selectElements(elements);
        } catch (ElementSelectException e) {
            source.sendMessage(Message.error(e.getReason()));
            return 0;
        }
        if (size == 1) {
            source.sendMessage(Message.success("easyarmorstands.success.entity-selected"));
        } else {
            source.sendMessage(Message.success("easyarmorstands.success.entity-selected.multiple", Component.text(size)));
        }
        return size;
    }
}
