package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementSpawnException;
import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.element.EntityElement;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.ElementSelection;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.history.HistoryManager;
import me.m56738.easyarmorstands.history.action.ActionFactory;
import me.m56738.easyarmorstands.history.action.ElementCreateAction;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.entity.Entity;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.reference.Reference;
import me.m56738.easyarmorstands.property.ImmutablePropertyContainer;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class CloneCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;
    private final Reference<ElementAccessChecker> accessChecker;
    private final Reference<HistoryManager> historyManager;
    private final Reference<ActionFactory> actionFactory;

    public CloneCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver, Reference<ElementAccessChecker> accessChecker, Reference<HistoryManager> historyManager, Reference<ActionFactory> actionFactory) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
        this.accessChecker = accessChecker;
        this.historyManager = historyManager;
        this.actionFactory = actionFactory;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("clone")
                .requires(adapter.permission(Permissions.CLONE))
                .executes(this::run);
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.clone");
    }

    private int run(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PlatformPlayer player = adapter.requireExecutorPlayer(source);
        ElementSelection selection = selectionResolver.selection(source);
        ElementAccessChecker accessChecker = adapter.require(this.accessChecker);
        ActionFactory actionFactory = adapter.require(this.actionFactory);

        List<Element> clones = new ArrayList<>();
        Component error = null;
        for (Element element : selection.elements()) {
            ElementType type = element.getType();
            PropertyContainer properties = ImmutablePropertyContainer.of(element.getProperties());
            Element clone;
            try {
                accessChecker.checkSpawn(player, type, properties);
                if (element instanceof EntityElement<?> entityElement && player.hasPermission(Permissions.COPY_ENTITY)) {
                    clone = cloneEntity(entityElement);
                } else {
                    clone = type.spawn(properties);
                }
            } catch (ElementSpawnException e) {
                error = e.getReason();
                continue;
            }
            if (clone != null) {
                clones.add(clone);
            }
        }

        int count = clones.size();
        Component description;
        if (count == 0) {
            source.sendMessage(Message.error(error != null ? error : Message.component("easyarmorstands.error.cannot-clone")));
            return 0;
        } else if (count == 1) {
            source.sendMessage(Message.success("easyarmorstands.success.entity-cloned"));
            description = Message.component("easyarmorstands.history.clone-element");
        } else {
            source.sendMessage(Message.success("easyarmorstands.success.entity-cloned.multiple", Component.text(count)));
            description = Message.component("easyarmorstands.history.clone-multiple");
        }

        List<ElementCreateAction> actions = new ArrayList<>();
        for (Element clone : clones) {
            actions.add(actionFactory.create(clone));
        }
        adapter.require(historyManager).getHistory(player).push(actions, description);
        return count;
    }

    private <E extends Entity> @Nullable EntityElement<E> cloneEntity(EntityElement<E> element) {
        PlatformEntity entity = PlatformTypes.internal(element.getEntity());
        E copy = element.getType().getEntityClass().cast(entity.copy(entity.location()));
        return element.getType().getElement(copy);
    }
}
