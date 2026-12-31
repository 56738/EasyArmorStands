package me.m56738.easyarmorstands.fabric.client;

import me.m56738.easyarmorstands.modded.client.EditorHud;
import me.m56738.easyarmorstands.modded.protocol.EditorHudPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class EasyArmorStandsFabricClient implements ClientModInitializer {
    private final EditorHud editorHud = new EditorHud();

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(EditorHudPayload.TYPE, (payload, _) ->
                editorHud.setState(payload));
        ClientPlayConnectionEvents.DISCONNECT.register((_, _) -> editorHud.clear());
        HudElementRegistry.replaceElement(VanillaHudElements.OVERLAY_MESSAGE, original -> new HudElement() {
            @Override
            public void update(DeltaTracker deltaTracker) {
                original.update(deltaTracker);
            }

            @Override
            public void extractRenderState(GuiGraphicsExtractor graphics) {
                editorHud.renderOverlayMessage(graphics, original::extractRenderState);
            }
        });
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.OVERLAY_MESSAGE,
                EditorHud.LAYER_ID,
                editorHud::extractRenderState);
    }
}
