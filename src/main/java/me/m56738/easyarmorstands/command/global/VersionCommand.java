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
import me.m56738.easyarmorstands.platform.reference.Reference;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;

public class VersionCommand<S> implements CommandDefinition<S> {
    private static final String URL = "https://github.com/56738/EasyArmorStands";

    private final CommandAdapter<S> adapter;
    private final Reference<EasyArmorStandsCommon> common;

    public VersionCommand(CommandAdapter<S> adapter, Reference<EasyArmorStandsCommon> common) {
        this.adapter = adapter;
        this.common = common;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("version")
                .requires(adapter.permission(Permissions.VERSION))
                .executes(this::run);
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.version");
    }

    private int run(CommandContext<S> context) throws CommandSyntaxException {
        EasyArmorStandsCommon common = adapter.require(this.common);
        CommandSource source = adapter.mapSource(context.getSource());
        source.sendMessage(Component.text("EasyArmorStands v" + common.getVersion(), NamedTextColor.GOLD));
        source.sendMessage(Component.text(URL).clickEvent(ClickEvent.openUrl(URL)));
        return Command.SINGLE_SUCCESS;
    }
}
