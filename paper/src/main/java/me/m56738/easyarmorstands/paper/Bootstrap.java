package me.m56738.easyarmorstands.paper;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.bootstrap.PluginProviderContext;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.command.CommandBuilder;
import me.m56738.easyarmorstands.command.session.SessionCommandHelper;
import me.m56738.easyarmorstands.message.TranslationManager;
import me.m56738.easyarmorstands.paper.command.element.display.ConvertCommand;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.paper.command.PaperCommandAdapter;
import me.m56738.easyarmorstands.platform.paper.command.PaperCommandRegistrar;
import me.m56738.easyarmorstands.platform.reference.Holder;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.Nullable;

@SuppressWarnings("UnstableApiUsage")
public class Bootstrap implements PluginBootstrap {
    private @Nullable BootstrapResult result;

    @Override
    public void bootstrap(BootstrapContext context) {
        Holder<EasyArmorStandsCommon> holder = new Holder<>();

        TranslationManager translationManager = new TranslationManager();
        translationManager.load(context.getDataDirectory(), context.getLogger());

        context.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            PaperCommandRegistrar registrar = new PaperCommandRegistrar(event.registrar());
            PaperCommandAdapter mapper = new PaperCommandAdapter();
            EasyArmorStandsCommon.registerCommands(registrar, mapper, holder,
                    (builder, helper) -> registerPaperCommands(builder, mapper, helper, holder));
        });

        result = new BootstrapResult(holder, translationManager);
    }

    public static void registerPaperCommands(
            CommandBuilder<CommandSourceStack> builder,
            CommandAdapter<CommandSourceStack> adapter,
            SessionCommandHelper<CommandSourceStack> helper,
            Holder<EasyArmorStandsCommon> holder) {
        builder.register(new ConvertCommand(adapter, helper, holder.map(EasyArmorStandsCommon::getElementTypeRegistry)));
    }

    @Override
    public JavaPlugin createPlugin(PluginProviderContext context) {
        if (result == null) {
            throw new IllegalStateException("Bootstrap was not successful");
        }

        return new Main(result.holder, result.translationManager);
    }

    private record BootstrapResult(
            Holder<EasyArmorStandsCommon> holder,
            TranslationManager translationManager) {
    }
}
