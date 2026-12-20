package me.m56738.easyarmorstands.command.session;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.util.Location;
import me.m56738.easyarmorstands.util.AlignAxis;
import me.m56738.easyarmorstands.util.Util;
import net.kyori.adventure.text.Component;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

import static com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg;
import static com.mojang.brigadier.arguments.DoubleArgumentType.getDouble;

public class AlignCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final SelectionResolver<S> selectionResolver;

    public AlignCommand(CommandAdapter<S> adapter, SelectionResolver<S> selectionResolver) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        LiteralArgumentBuilder<S> root = LiteralArgumentBuilder.<S>literal("align")
                .requires(adapter.permission(Permissions.ALIGN))
                .executes(context -> run(context, AlignAxis.ALL, null, null));
        for (AlignAxis axis : AlignAxis.values()) {
            root.then(LiteralArgumentBuilder.<S>literal(axis.name().toLowerCase(Locale.ROOT))
                    .executes(context -> run(context, axis, null, null))
                    .then(RequiredArgumentBuilder.<S, Double>argument("value", doubleArg(0.001, 1))
                            .executes(context -> run(context, axis, getDouble(context, "value"), null))
                            .then(RequiredArgumentBuilder.<S, Double>argument("offset", doubleArg(-1, 1))
                                    .executes(context -> run(context, axis, getDouble(context, "value"), getDouble(context, "offset"))))));
        }
        return root;
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.align");
    }

    private int run(CommandContext<S> context, AlignAxis axis, @Nullable Double value, @Nullable Double offset) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        Element element = selectionResolver.element(context);
        PropertyContainer properties = selectionResolver.properties(context, element);

        Property<Location> property = properties.get(EntityPropertyTypes.LOCATION);
        Vector3d offsetVector = new Vector3d();
        if (value == null) {
            // None specified: Snap to the middle of the bottom of a block
            value = 1.0;
            offsetVector.set(0.5, 0.0, 0.5);
        } else if (offset != null) {
            offsetVector.set(offset, offset, offset);
        }
        Location location = property.getValue();
        Vector3dc position = axis.snap(location.position(), value, offsetVector, new Vector3d());
        location = location.withPosition(position);
        if (!property.setValue(location)) {
            source.sendMessage(Message.error("easyarmorstands.error.cannot-move"));
            return 0;
        }
        properties.commit();
        source.sendMessage(Message.success("easyarmorstands.success.moved", Util.formatPosition(position)));
        return Command.SINGLE_SUCCESS;
    }
}
