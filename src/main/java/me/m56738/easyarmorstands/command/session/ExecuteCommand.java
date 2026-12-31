package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.EntityElement;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.VanillaCommand;
import net.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Redirects to the vanilla execute command, as and at every selected entity.
 */
public class ExecuteCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SessionCommandHelper<S> helper;
    private final VanillaCommand<S> vanillaCommand;

    public ExecuteCommand(CommandAdapter<S> adapter, SessionCommandHelper<S> helper, VanillaCommand<S> vanillaCommand) {
        this.adapter = adapter;
        this.helper = helper;
        this.vanillaCommand = vanillaCommand;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("execute")
                .requires(vanillaCommand.requirement())
                .forward(vanillaCommand.node(), this::createSources, false);
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.execute");
    }

    private Collection<S> createSources(CommandContext<S> context) throws CommandSyntaxException {
        S source = context.getSource();
        List<S> sources = new ArrayList<>();
        for (Element element : helper.selection(adapter.mapSource(source)).elements()) {
            if (element instanceof EntityElement<?> entityElement) {
                sources.add(adapter.withEntity(source, PlatformTypes.internal(entityElement.getEntity())));
            }
        }
        if (sources.isEmpty()) {
            throw adapter.createException(Component.translatable("easyarmorstands.error.nothing-selected"));
        }
        return sources;
    }
}
