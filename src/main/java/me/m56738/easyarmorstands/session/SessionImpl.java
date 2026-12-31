package me.m56738.easyarmorstands.session;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.editor.EyeRay;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.button.ButtonFactory;
import me.m56738.easyarmorstands.api.editor.button.ButtonHandlerContext;
import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.editor.context.ScopeKey;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleFactory;
import me.m56738.easyarmorstands.api.editor.input.Input;
import me.m56738.easyarmorstands.api.editor.input.InputCategory;
import me.m56738.easyarmorstands.api.editor.input.InputFactory;
import me.m56738.easyarmorstands.api.editor.layer.ElementLayer;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.editor.layer.LayerFactory;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementSelector;
import me.m56738.easyarmorstands.editor.layer.ButtonElementSelector;
import me.m56738.easyarmorstands.multi.layer.MultiElementLayer;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.protocol.EditorHudState;
import me.m56738.easyarmorstands.protocol.InputHint;
import me.m56738.easyarmorstands.session.context.ButtonHitContextImpl;
import me.m56738.easyarmorstands.session.context.ClickContextImpl;
import me.m56738.easyarmorstands.session.context.LayerContextImpl;
import me.m56738.easyarmorstands.session.context.LayerContextImpl.ButtonEntry;
import me.m56738.easyarmorstands.session.context.LayerContextImpl.InputEntry;
import me.m56738.easyarmorstands.shape.InterpolationResolver;
import me.m56738.easyarmorstands.shape.ShapeManager;
import me.m56738.easyarmorstands.shape.ShapeProviderFactory;
import me.m56738.easyarmorstands.util.Util;
import me.m56738.gizmo.api.GizmoInterpolation;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.title.Title;
import net.kyori.adventure.title.TitlePart;
import org.jetbrains.annotations.UnmodifiableView;
import org.joml.Math;
import org.joml.Matrix4dc;
import org.joml.Vector2dc;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class SessionImpl implements Session {
    private static final Title.Times titleTimes = Title.Times.times(Duration.ZERO, Duration.ofSeconds(2), Duration.ofSeconds(1));
    private final LinkedList<Layer> layerStack = new LinkedList<>();
    // Each time a layer is pushed, it draws in a new scope, so it never takes over the shapes of another layer
    private final Map<Layer, ScopeKey> layerScopes = new IdentityHashMap<>();
    private final EasyArmorStandsCommon eas;
    private final SessionSnapper snapper;
    private final ShapeManager shapes;
    private final InterpolationResolver interpolationResolver;
    private final ButtonFactory buttonFactory = new ButtonFactoryImpl(this);
    private final ToolHandleFactory toolHandleFactory;
    private final LayerFactory layerFactory;
    private final InputFactory inputFactory;
    private final List<Input> inputs = new ArrayList<>();
    private PlatformPlayer player;
    private int clickTicks = 5;
    private boolean valid = true;
    private Component currentTitle = Component.empty();
    private Component currentSubtitle = Component.empty();
    private Component currentActionBar = Component.empty();
    private EditorHudState currentClientHud = EditorHudState.EMPTY;
    private boolean sentVanillaOverlay;
    private int overlayTicks;
    private boolean toolRequired;
    private InputCategory inputCategory = InputCategory.PRIMARY;
    private boolean hasSecondaryInputs;
    private @Nullable EyeRay eyeRay;

    public SessionImpl(EasyArmorStandsCommon eas, PlatformPlayer player) {
        this.eas = eas;
        this.player = player;
        this.snapper = new SessionSnapper(player);
        ShapeProviderFactory shapeProviderFactory = eas.shapeProviderFactory().get();
        this.shapes = new ShapeManager(shapeProviderFactory.createShapeProvider(player));
        this.interpolationResolver = new InterpolationResolver(shapeProviderFactory);
        this.toolHandleFactory = new ToolHandleFactoryImpl(eas.getTransactionFactory(), this);
        this.layerFactory = new LayerFactoryImpl(eas, this);
        this.inputFactory = new InputFactoryImpl(eas, this);
    }

    @Override
    public @Nullable Layer getLayer() {
        return layerStack.peek();
    }

    public @UnmodifiableView List<Layer> getLayerStack() {
        return Collections.unmodifiableList(layerStack);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends Layer> @Nullable T findLayer(Class<T> type) {
        for (Layer layer : layerStack) {
            if (type.isAssignableFrom(layer.getClass())) {
                return (T) layer;
            }
        }
        return null;
    }

    private static final double SCALE_MIN_DISTANCE = 5.0;
    private static final double SCALE_MAX_DISTANCE = 64.0;
    private static final double BUTTON_RANGE = 64.0;
    private static final double LOOK_THRESHOLD = 0.1;

    @Override
    public double getScale(Vector3dc position) {
        Vector3dc eyePosition = player.eyeLocation().position();
        double distance = Math.clamp(SCALE_MIN_DISTANCE, SCALE_MAX_DISTANCE, eyePosition.distance(position));
        return distance / SCALE_MIN_DISTANCE;
    }

    @Override
    public void pushLayer(Layer layer) {
        if (!valid) {
            return;
        }
        if (layerStack.contains(layer)) {
            throw new IllegalStateException("Layer is already on the stack");
        }
        layerStack.push(layer);
        layerScopes.put(layer, ScopeKey.unique(layer.toString()));
        layer.onOpen();
    }

    @Override
    public void popLayer() {
        if (!valid) {
            return;
        }
        Layer layer = layerStack.pop();
        layerScopes.remove(layer);
        layer.onClose();
    }

    @Override
    public void returnToLayer(Layer target) {
        int count = layerStack.indexOf(target);
        for (int i = 0; i < count; i++) {
            popLayer();
        }
    }

    @Override
    public void clearLayers() {
        if (!valid) {
            return;
        }
        closeLayers();
    }

    private void closeLayers() {
        List<Layer> layers = new ArrayList<>(layerStack);
        layerStack.clear();
        layerScopes.clear();
        for (Layer layer : layers) {
            layer.onClose();
        }
    }

    private boolean hasClickCooldown(ClickContext.Type type) {
        return type != ClickContext.Type.SWAP_HANDS && type != ClickContext.Type.DROP;
    }

    public boolean handleClick(ClickContextImpl context) {
        if (!valid) {
            return false;
        }
        Layer layer = layerStack.peek();
        if (layer == null) {
            return false;
        }

        if (hasClickCooldown(context.getType()) && clickTicks > 0) {
            return true;
        }
        clickTicks = 5;

        eyeRay = createEyeRay();
        if (layer.onClick(context)) {
            return true;
        }

        for (Input input : inputs) {
            if (input.getCategory() == inputCategory && input.getClickType() == context.getType()) {
                input.execute(context);
                return true;
            }
        }

        return context.getType() != ClickContext.Type.DROP;
    }

    @Override
    public @Nullable Element getElement() {
        for (Layer layer : layerStack) {
            if (layer instanceof ElementLayer elementLayer) {
                return elementLayer.getElement();
            }
        }
        return null;
    }

    @Override
    public List<Element> getElements() {
        return getElements(layerStack);
    }

    private static List<Element> getElements(List<Layer> layers) {
        for (Layer layer : layers) {
            if (layer instanceof ElementLayer elementLayer) {
                return Collections.singletonList(elementLayer.getElement());
            } else if (layer instanceof MultiElementLayer multiElementLayer) {
                return multiElementLayer.getElements();
            }
        }
        return Collections.emptyList();
    }

    private void removeInvalidLayers() {
        Layer lowestInvalidLayer = null;
        for (Layer layer : layerStack) {
            if (!layer.isValid()) {
                lowestInvalidLayer = layer;
            }
        }
        if (lowestInvalidLayer != null) {
            returnToLayer(lowestInvalidLayer);
            popLayer();
        }
    }

    /**
     * Layers which don't have an element themselves, such as tools, follow the elements of the layer below them.
     */
    private GizmoInterpolation getInterpolation(List<Layer> layers, int index) {
        return interpolationResolver.resolve(getElements(layers.subList(index, layers.size())));
    }

    boolean update() {
        if (clickTicks > 0) {
            clickTicks--;
        }

        removeInvalidLayers();

        eyeRay = createEyeRay();

        Layer currentLayer = layerStack.peek();
        List<Layer> layers = new ArrayList<>(layerStack);
        for (int i = 1; i < layers.size(); i++) {
            Layer layer = layers.get(i);
            layer.update(new LayerContextImpl(shapes, interpolationResolver, layerScopes.get(layer), getInterpolation(layers, i), false));
        }
        LayerContextImpl context = new LayerContextImpl(shapes, interpolationResolver, currentLayer != null ? layerScopes.get(currentLayer) : null, getInterpolation(layers, 0), true);
        if (currentLayer != null) {
            currentLayer.update(context);
        }

        ButtonEntry focusedButton = null;
        Vector3dc focusedCursor = null;
        int bestPriority = Integer.MIN_VALUE;
        double bestDistance = Double.POSITIVE_INFINITY;
        EyeRay ray = getEyeRay();
        List<ButtonHitContextImpl.Hit> hits = new ArrayList<>();
        for (LayerContextImpl.Entry entry : context.getEntries()) {
            if (entry instanceof ButtonEntry buttonEntry) {
                buttonEntry.button().intersect(ray, new ButtonHitContextImpl(buttonEntry, hits));
            }
        }
        for (ButtonHitContextImpl.Hit hit : hits) {
            Vector3dc position = hit.getPosition();
            int priority = hit.getPriority();
            if (priority < bestPriority) {
                continue;
            }
            double distance = position.distanceSquared(ray.origin());
            if (priority > bestPriority || distance < bestDistance) {
                focusedButton = hit.getButton();
                focusedCursor = position;
                bestPriority = priority;
                bestDistance = distance;
            }
        }

        List<Input> focusedInputs = new ArrayList<>();
        if (focusedButton != null) {
            Vector3dc cursor = focusedCursor;
            focusedButton.handler().onUpdate(new ButtonHandlerContext() {
                @Override
                public void addInput(Input input) {
                    focusedInputs.add(input);
                }

                @Override
                public Vector3dc getCursor() {
                    return cursor;
                }
            });
        }

        inputs.clear();
        for (LayerContextImpl.Entry entry : context.getEntries()) {
            if (entry instanceof InputEntry(Input input)) {
                inputs.add(input);
            } else if (entry == focusedButton) {
                inputs.addAll(focusedInputs);
            }
        }

        List<Input> primaryInputs = collectDeduplicatedInputs(InputCategory.PRIMARY);
        List<Input> secondaryInputs = collectDeduplicatedInputs(InputCategory.SECONDARY);
        hasSecondaryInputs = !secondaryInputs.isEmpty();

        inputCategory = InputCategory.PRIMARY;
        if (player.isSneaking() && hasSecondaryInputs) {
            inputCategory = InputCategory.SECONDARY;
        }

        List<Input> activeInputs = inputCategory == InputCategory.SECONDARY ? secondaryInputs : primaryInputs;
        Set<Input> availableInputs = new HashSet<>(activeInputs);

        // Only highlight the focused button if one of its inputs can be used
        if (focusedButton != null && focusedInputs.stream().noneMatch(availableInputs::contains)) {
            focusedButton = null;
        }

        for (LayerContextImpl.Entry entry : context.getEntries()) {
            if (entry instanceof ButtonEntry buttonEntry) {
                buttonEntry.button().draw(context.createButtonDrawContext(buttonEntry, buttonEntry == focusedButton));
            }
        }

        Component pendingSubtitle = focusedButton != null ? focusedButton.handler().getName() : context.getSubtitle();
        List<InputHint> activeHints = createInputHints(activeInputs);

        shapes.apply();

        if (eas.editorHudSender().canSend(player)) {
            clearVanillaOverlayIfNeeded();
            updateClientHud(new EditorHudState(context.getActionBar(), pendingSubtitle, activeHints));
        } else {
            currentClientHud = EditorHudState.EMPTY;
            Component pendingActionBar = createActionBar(context.getActionBar(), activeHints);
            updateOverlay(context.getTitle(), pendingSubtitle, pendingActionBar);
        }

        return player.isValid();
    }

    private void updateOverlay(Component pendingTitle, Component pendingSubtitle, Component pendingActionBar) {
        // Resend everything once per second
        // Send changes immediately
        sentVanillaOverlay = true;

        boolean resendOverlay = overlayTicks <= 0;
        if (resendOverlay) {
            overlayTicks = 20;
            player.sendTitlePart(TitlePart.TIMES, titleTimes);
        }
        overlayTicks--;

        if (resendOverlay || !Objects.equals(currentTitle, pendingTitle) || !Objects.equals(currentSubtitle, pendingSubtitle)) {
            currentTitle = pendingTitle;
            currentSubtitle = pendingSubtitle;
            player.sendTitlePart(TitlePart.SUBTITLE, currentSubtitle);
            player.sendTitlePart(TitlePart.TITLE, currentTitle);
        }

        if (resendOverlay || !Objects.equals(currentActionBar, pendingActionBar)) {
            currentActionBar = pendingActionBar;
            player.sendActionBar(currentActionBar);
        }
    }

    private void clearVanillaOverlayIfNeeded() {
        if (!sentVanillaOverlay) {
            return;
        }
        player.clearTitle();
        player.sendActionBar(Component.empty());
        currentTitle = Component.empty();
        currentSubtitle = Component.empty();
        currentActionBar = Component.empty();
        overlayTicks = 0;
        sentVanillaOverlay = false;
    }

    private List<Input> collectDeduplicatedInputs(InputCategory category) {
        List<Input> result = new ArrayList<>();
        EnumSet<ClickContext.Type> seen = EnumSet.noneOf(ClickContext.Type.class);
        for (Input input : inputs) {
            if (input.getCategory() == category && seen.add(input.getClickType())) {
                result.add(input);
            }
        }
        return result;
    }

    private List<InputHint> createInputHints(List<Input> activeInputs) {
        if (!eas.getConfiguration().inputHints) {
            return List.of();
        }
        List<InputHint> hints = new ArrayList<>(activeInputs.size() + 1);
        for (Input input : activeInputs) {
            hints.add(new InputHint(
                    getKey(input.getClickType()),
                    input.getName().applyFallbackStyle(input.getStyle())));
        }
        if (inputCategory == InputCategory.PRIMARY && hasSecondaryInputs) {
            hints.add(new InputHint(
                    Component.translatable("key.sneak"),
                    Component.translatable("easyarmorstands.input.more").applyFallbackStyle(Style.style(NamedTextColor.GRAY))));
        }
        return List.copyOf(hints);
    }

    private void updateClientHud(EditorHudState pendingClientHud) {
        if (!Objects.equals(currentClientHud, pendingClientHud)) {
            currentClientHud = pendingClientHud;
            eas.editorHudSender().send(player, currentClientHud);
        }
    }

    private Component createActionBar(Component value, List<InputHint> hints) {
        if (hints.isEmpty()) {
            return value;
        }

        TextComponent.Builder builder = Component.text();
        builder.append(value);

        for (InputHint hint : hints) {
            builder.append(createInput(hint.key(), hint.label()));
        }

        return builder.build();
    }

    private Component createInput(Component key, Component label) {
        return Component.text()
                .append(Component.text("  ["))
                .append(key)
                .append(Component.text("] "))
                .append(label)
                .build()
                .applyFallbackStyle(label.style());
    }

    private Component getKey(ClickContext.Type type) {
        if (type == ClickContext.Type.LEFT_CLICK) {
            return Component.keybind("key.attack");
        } else if (type == ClickContext.Type.RIGHT_CLICK) {
            return Component.keybind("key.use");
        } else if (type == ClickContext.Type.SWAP_HANDS) {
            return Component.keybind("key.swapOffhand");
        } else if (type == ClickContext.Type.DROP) {
            return Component.keybind("key.drop");
        }
        return Component.empty();
    }

    void stop() {
        closeLayers();
        clearVanillaOverlayIfNeeded();
        if (!currentClientHud.isEmpty() && eas.editorHudSender().canSend(player)) {
            eas.editorHudSender().send(player, EditorHudState.EMPTY);
        }
        currentClientHud = EditorHudState.EMPTY;
        shapes.clear();
        valid = false;
    }

    public double getRange() {
        return BUTTON_RANGE;
    }

    public double getLookThreshold() {
        return LOOK_THRESHOLD;
    }

    public boolean isValid() {
        return valid;
    }

    public void setPlayer(PlatformPlayer player) {
        this.player = player;
    }

    @Override
    public PlatformPlayer getPlayer() {
        return player;
    }

    @Override
    public EyeRay getEyeRay() {
        if (eyeRay == null) {
            eyeRay = createEyeRay();
        }
        return eyeRay;
    }

    private EyeRay createEyeRay() {
        double length = getRange();
        Location eyeLocation = player.eyeLocation();
        double threshold = getLookThreshold();
        return new EyeRayImpl(PlatformTypes.internal(eyeLocation.world()), eyeLocation, length, threshold);
    }

    @Override
    public EyeRay getEyeRay(Vector2dc cursor) {
        double length = getRange();
        Location eyeLocation = player.eyeLocation();
        Matrix4dc eyeMatrix = eyeMatrix(eyeLocation);
        Vector3d origin = eyeMatrix.transformPosition(cursor.x(), cursor.y(), 0, new Vector3d());
        Location location = eyeLocation.withPosition(origin);
        double threshold = getLookThreshold();
        return new EyeRayImpl(PlatformTypes.internal(location.world()), location, length, threshold);
    }

    private Matrix4dc eyeMatrix(Location eyeLocation) {
        return Util.toMatrix4d(eyeLocation);
    }

    @Override
    public ButtonFactory getButtonFactory() {
        return buttonFactory;
    }

    @Override
    public ToolHandleFactory getToolHandleFactory() {
        return toolHandleFactory;
    }

    @Override
    public LayerFactory getLayerFactory() {
        return layerFactory;
    }

    @Override
    public InputFactory getInputFactory() {
        return inputFactory;
    }

    @Override
    public SessionSnapper getSnapper() {
        return snapper;
    }

    @Override
    public ElementSelector createElementSelector(Element element, Button button) {
        return new ButtonElementSelector(this, element, button);
    }

    public boolean isToolRequired() {
        return toolRequired;
    }

    public void setToolRequired(boolean toolRequired) {
        this.toolRequired = toolRequired;
    }
}
