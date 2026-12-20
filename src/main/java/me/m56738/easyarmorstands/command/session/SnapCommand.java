package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.session.SessionImpl;
import me.m56738.easyarmorstands.session.SessionSnapper;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

public class SnapCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;

    public SnapCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("snap")
                .requires(adapter.permission(Permissions.SNAP))
                .then(LiteralArgumentBuilder.<S>literal("angle")
                        .executes(context -> setAngleIncrement(context, null))
                        .then(RequiredArgumentBuilder.<S, Double>argument("value", DoubleArgumentType.doubleArg(0, 90))
                                .executes(context -> setAngleIncrement(context, DoubleArgumentType.getDouble(context, "value")))))
                .then(LiteralArgumentBuilder.<S>literal("move")
                        .executes(context -> setPositionIncrement(context, null))
                        .then(RequiredArgumentBuilder.<S, Double>argument("value", DoubleArgumentType.doubleArg(0, 10))
                                .executes(context -> setPositionIncrement(context, DoubleArgumentType.getDouble(context, "value")))));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.snap.move");
    }

    private int setAngleIncrement(CommandContext<S> context, @Nullable Double value) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        SessionImpl session = selectionResolver.session(context);
        if (value == null) {
            value = SessionSnapper.DEFAULT_ANGLE_INCREMENT;
            if (value == session.snapper().getAngleIncrement()) {
                value = 0.0;
            }
        } else {
            value = Math.toRadians(value);
        }
        session.snapper().setAngleIncrement(value);
        source.sendMessage(Message.success("easyarmorstands.success.snap-changed.angle", Component.text(Math.toDegrees(value))));
        return Command.SINGLE_SUCCESS;
    }

    private int setPositionIncrement(CommandContext<S> context, @Nullable Double value) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        SessionImpl session = selectionResolver.session(context);
        if (value == null) {
            value = SessionSnapper.DEFAULT_POSITION_INCREMENT;
            if (value == session.snapper().getPositionIncrement()) {
                value = 0.0;
            }
        }
        session.snapper().setOffsetIncrement(value);
        session.snapper().setPositionIncrement(value);
        source.sendMessage(Message.success("easyarmorstands.success.snap-changed.position", Component.text(value)));
        return Command.SINGLE_SUCCESS;
    }
}
