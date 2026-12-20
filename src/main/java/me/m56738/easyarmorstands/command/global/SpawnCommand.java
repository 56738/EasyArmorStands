package me.m56738.easyarmorstands.command.global;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.Player;
import me.m56738.easyarmorstands.platform.reference.Reference;
import net.kyori.adventure.text.Component;

public class SpawnCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final Reference<EasyArmorStandsCommon> common;

    public SpawnCommand(CommandAdapter<S> adapter, Reference<EasyArmorStandsCommon> common) {
        this.adapter = adapter;
        this.common = common;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("spawn")
                .requires(adapter.permission(Permissions.SPAWN))
                .executes(this::run);
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.spawn");
    }

    private int run(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.mapSource(context.getSource());
        Player player = adapter.requireExecutorPlayer(source);
        EasyArmorStandsCommon common = adapter.require(this.common);
        common.openSpawnMenu(player);
        return Command.SINGLE_SUCCESS;
    }
}
