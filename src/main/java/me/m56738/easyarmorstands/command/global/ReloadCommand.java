package me.m56738.easyarmorstands.command.global;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.reference.Reference;
import net.kyori.adventure.text.Component;

public class ReloadCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final Reference<EasyArmorStandsCommon> common;

    public ReloadCommand(CommandAdapter<S> adapter, Reference<EasyArmorStandsCommon> common) {
        this.adapter = adapter;
        this.common = common;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("reload")
                .requires(adapter.permission(Permissions.RELOAD))
                .executes(this::run);
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.reload");
    }

    private int run(CommandContext<S> context) throws CommandSyntaxException {
        EasyArmorStandsCommon common = adapter.require(this.common);
        CommandSource source = adapter.mapSource(context.getSource());
        common.reload();
        source.sendMessage(Message.success("easyarmorstands.success.reloaded-config"));
        return Command.SINGLE_SUCCESS;
    }
}
