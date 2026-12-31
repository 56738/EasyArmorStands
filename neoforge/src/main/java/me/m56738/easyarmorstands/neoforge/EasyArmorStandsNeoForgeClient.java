package me.m56738.easyarmorstands.neoforge;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import me.m56738.easyarmorstands.config.schema.EasConfigSchema;
import me.m56738.easyarmorstands.modded.client.EditorHud;
import me.m56738.easyarmorstands.modded.protocol.EditorHudPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.ConfigurationScreen.ConfigurationSectionScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jspecify.annotations.Nullable;

@Mod(value = EasyArmorStandsMod.MOD_ID, dist = Dist.CLIENT)
public class EasyArmorStandsNeoForgeClient {
    private final EditorHud editorHud = new EditorHud();

    public EasyArmorStandsNeoForgeClient(IEventBus modBus, ModContainer modContainer) {
        modBus.addListener(RegisterClientPayloadHandlersEvent.class, event ->
                event.register(EditorHudPayload.TYPE, (payload, _) -> editorHud.setState(payload)));
        modBus.addListener(RegisterHudLayersEvent.class, event -> {
            event.wrapLayer(VanillaHudLayers.OVERLAY_MESSAGE, original -> graphics ->
                    editorHud.renderOverlayMessage(graphics, original::render));
            event.registerAbove(VanillaHudLayers.OVERLAY_MESSAGE, EditorHud.LAYER_ID, editorHud::extractRenderState);
        });
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, _ -> editorHud.clear());

        modContainer.registerExtensionPoint(IConfigScreenFactory.class,
                (container, parent) -> new ConfigurationScreen(container, parent,
                        (screen, type, modConfig, title) -> new ConfigurationSectionScreen(screen, type, modConfig, title) {
                            @Override
                            protected void addTitle() {
                                if (minecraft.getSingleplayerServer() == null && minecraft.getCurrentServer() != null) {
                                    Component warning = Component.translatable("easyarmorstands.configuration.remote-server-notice")
                                            .withStyle(ChatFormatting.YELLOW);
                                    LinearLayout header = layout.addToHeader(LinearLayout.vertical().spacing(4));
                                    header.defaultCellSetting().alignHorizontallyCenter();
                                    header.addChild(new StringWidget(this.title, this.font));
                                    header.addChild(new MultiLineTextWidget(warning, this.font)
                                            .setCentered(true)
                                            .setMaxWidth(this.width - 20));
                                    layout.setHeaderHeight(48);
                                } else {
                                    super.addTitle();
                                }
                            }

                            @Override
                            protected @Nullable Element createSection(String key, UnmodifiableConfig subconfig, UnmodifiableConfig subsection) {
                                if (!EasConfigSchema.ROOT.isGuiVisible(context.keylist(), key)) {
                                    return null;
                                }
                                return super.createSection(key, subconfig, subsection);
                            }
                        }));
    }
}
