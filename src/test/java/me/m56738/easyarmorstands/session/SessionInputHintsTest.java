package me.m56738.easyarmorstands.session;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.input.Input;
import me.m56738.easyarmorstands.api.editor.input.InputCategory;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.config.EasConfig;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.reference.Holder;
import me.m56738.easyarmorstands.platform.world.PlatformWorld;
import me.m56738.easyarmorstands.protocol.EditorHudSender;
import me.m56738.easyarmorstands.protocol.EditorHudState;
import me.m56738.easyarmorstands.protocol.InputHint;
import me.m56738.easyarmorstands.shape.GizmoShapeProvider;
import me.m56738.easyarmorstands.shape.ShapeProviderFactory;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.joml.Vector3d;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SessionInputHintsTest {
    private EasyArmorStandsCommon eas;
    private PlatformPlayer player;
    private EasConfig config;
    private RecordingEditorHudSender hudSender;
    private SessionImpl session;
    private boolean sneaking;

    @BeforeEach
    void setUp() {
        eas = mock();
        player = mock();
        PlatformWorld world = mock();
        GizmoShapeProvider shapeProvider = mock();
        config = new EasConfig();
        hudSender = new RecordingEditorHudSender();

        when(player.uniqueId()).thenReturn(UUID.randomUUID());
        when(player.isValid()).thenReturn(true);
        when(player.isSneaking()).thenAnswer(_ -> sneaking);
        when(player.eyeLocation()).thenReturn(Location.of(world, new Vector3d(0, 0, 0), 0, 0));

        when(eas.getConfiguration()).thenReturn(config);
        when(eas.editorHudSender()).thenReturn(hudSender);
        ShapeProviderFactory shapeProviderFactory = mock();
        when(shapeProviderFactory.createShapeProvider(any())).thenReturn(shapeProvider);
        when(eas.shapeProviderFactory()).thenReturn(Holder.of(shapeProviderFactory));

        session = new SessionImpl(eas, player);
    }

    @Test
    void vanillaClientReceivesHintsInActionBar() {
        hudSender.canSend = false;
        session.pushLayer(testLayer(Component.text("Status"), Component.text("Head"), List.of(
                testInput("Select", NamedTextColor.GREEN, ClickContext.Type.RIGHT_CLICK, InputCategory.PRIMARY),
                testInput("Box", NamedTextColor.AQUA, ClickContext.Type.RIGHT_CLICK, InputCategory.SECONDARY)
        )));

        session.update();

        assertTrue(hudSender.sent.isEmpty());
        Component actionBar = lastActionBar();
        String plain = PlainTextComponentSerializer.plainText().serialize(actionBar);
        assertTrue(plain.contains("Status"), plain);
        assertTrue(plain.contains("Select"), plain);
        assertFalse(plain.contains("Box"), plain);
    }

    @Test
    void moddedClientReceivesStatusCursorAndHintsWithoutTouchingVanillaOverlay() {
        hudSender.canSend = true;
        session.pushLayer(testLayer(Component.text("Status"), Component.text("Head"), List.of(
                testInput("Select", NamedTextColor.GREEN, ClickContext.Type.RIGHT_CLICK, InputCategory.PRIMARY),
                testInput("Duplicate", NamedTextColor.RED, ClickContext.Type.RIGHT_CLICK, InputCategory.PRIMARY),
                testInput("Menu", NamedTextColor.YELLOW, ClickContext.Type.SWAP_HANDS, InputCategory.PRIMARY),
                testInput("Box", NamedTextColor.AQUA, ClickContext.Type.RIGHT_CLICK, InputCategory.SECONDARY)
        )));

        session.update();

        verify(player, never()).sendActionBar(any());
        verify(player, never()).sendTitlePart(any(), any());
        verify(player, never()).clearTitle();

        assertEquals(1, hudSender.sent.size());
        EditorHudState first = hudSender.sent.getFirst();
        assertEquals(Component.text("Status"), first.status());
        assertEquals(Component.text("Head"), first.cursor());
        List<InputHint> primaryHints = first.hints();
        assertEquals(3, primaryHints.size());
        assertEquals(Component.keybind("key.use"), primaryHints.get(0).key());
        assertEquals(Component.text("Select", NamedTextColor.GREEN), primaryHints.get(0).label());
        assertEquals(Component.keybind("key.swapOffhand"), primaryHints.get(1).key());
        assertEquals(Component.text("Menu", NamedTextColor.YELLOW), primaryHints.get(1).label());
        assertEquals(Component.translatable("key.sneak"), primaryHints.get(2).key());
        assertEquals(Component.translatable("easyarmorstands.input.more", NamedTextColor.GRAY), primaryHints.get(2).label());

        // Unchanged update should not resend HUD state
        session.update();
        assertEquals(1, hudSender.sent.size());

        // Sneaking switches to secondary hints
        sneaking = true;
        session.update();
        assertEquals(2, hudSender.sent.size());
        List<InputHint> secondaryHints = hudSender.sent.get(1).hints();
        assertEquals(1, secondaryHints.size());
        assertEquals(Component.keybind("key.use"), secondaryHints.getFirst().key());
        assertEquals(Component.text("Box", NamedTextColor.AQUA), secondaryHints.getFirst().label());

        // Releasing sneak switches back to primary hints + More
        sneaking = false;
        session.update();
        assertEquals(3, hudSender.sent.size());
        assertEquals(first, hudSender.sent.get(2));

        // Disabling input-hints clears only hints while keeping status and cursor
        config.inputHints = false;
        session.update();
        assertEquals(4, hudSender.sent.size());
        assertEquals(Component.text("Status"), hudSender.sent.get(3).status());
        assertEquals(Component.text("Head"), hudSender.sent.get(3).cursor());
        assertTrue(hudSender.sent.get(3).hints().isEmpty());

        // stop() sends EMPTY state and still never touches vanilla action bar / title
        session.stop();
        assertEquals(5, hudSender.sent.size());
        assertEquals(EditorHudState.EMPTY, hudSender.sent.get(4));
        verify(player, never()).sendActionBar(any());
        verify(player, never()).clearTitle();
    }

    @Test
    void delayedChannelRegistrationClearsVanillaOverlayAndSwitchesToClientHud() {
        hudSender.canSend = false;
        session.pushLayer(testLayer(Component.text("Status"), Component.text("Head"), List.of(
                testInput("Menu", NamedTextColor.YELLOW, ClickContext.Type.SWAP_HANDS, InputCategory.PRIMARY)
        )));

        session.update();
        assertTrue(hudSender.sent.isEmpty());
        assertTrue(PlainTextComponentSerializer.plainText().serialize(lastActionBar()).contains("Menu"));

        clearInvocations(player);
        hudSender.canSend = true;
        session.update();

        // Clears the previously sent vanilla overlay once, then switches to client HUD
        verify(player).clearTitle();
        verify(player).sendActionBar(Component.empty());
        assertEquals(1, hudSender.sent.size());
        assertEquals(Component.text("Status"), hudSender.sent.getFirst().status());
        assertEquals(Component.text("Head"), hudSender.sent.getFirst().cursor());
        assertEquals(1, hudSender.sent.getFirst().hints().size());
    }

    private Component lastActionBar() {
        ArgumentCaptor<Component> captor = ArgumentCaptor.forClass(Component.class);
        verify(player, atLeastOnce()).sendActionBar(captor.capture());
        return captor.getValue();
    }

    private static Layer testLayer(Component actionBar, Component subtitle, List<Input> layerInputs) {
        return new Layer() {
            @Override
            public boolean isValid() {
                return true;
            }

            @Override
            public void update(LayerContext context) {
                context.actionBar(actionBar);
                context.subtitle(subtitle);
                for (Input input : layerInputs) {
                    context.input(input);
                }
            }
        };
    }

    private static Input testInput(String name, NamedTextColor color, ClickContext.Type clickType, InputCategory category) {
        return new Input() {
            @Override
            public Component getName() {
                return Component.text(name);
            }

            @Override
            public Style getStyle() {
                return Style.style(color);
            }

            @Override
            public ClickContext.Type getClickType() {
                return clickType;
            }

            @Override
            public InputCategory getCategory() {
                return category;
            }

            @Override
            public void execute(ClickContext context) {
            }
        };
    }

    private static final class RecordingEditorHudSender implements EditorHudSender {
        boolean canSend;
        final List<EditorHudState> sent = new ArrayList<>();

        @Override
        public boolean canSend(PlatformPlayer player) {
            return canSend;
        }

        @Override
        public void send(PlatformPlayer player, EditorHudState state) {
            sent.add(state);
        }
    }
}
