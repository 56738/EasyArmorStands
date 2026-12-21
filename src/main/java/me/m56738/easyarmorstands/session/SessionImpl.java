package me.m56738.easyarmorstands.session;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.editor.EyeRay;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.button.ButtonHandlerContext;
import me.m56738.easyarmorstands.api.editor.button.ButtonProvider;
import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.editor.context.ScopeKey;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleProvider;
import me.m56738.easyarmorstands.api.editor.input.Category;
import me.m56738.easyarmorstands.api.editor.input.Input;
import me.m56738.easyarmorstands.api.editor.input.InputProvider;
import me.m56738.easyarmorstands.api.editor.layer.ElementLayer;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.editor.layer.LayerProvider;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementSelector;
import me.m56738.easyarmorstands.api.element.SelectableElement;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.config.EasConfig;
import me.m56738.easyarmorstands.config.InputHintsConfig;
import me.m56738.easyarmorstands.editor.layer.ButtonElementSelector;
import me.m56738.easyarmorstands.group.GroupMember;
import me.m56738.easyarmorstands.group.layer.GroupRootLayer;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.property.TrackedPropertyContainer;
import me.m56738.easyarmorstands.session.context.ButtonHitContextImpl;
import me.m56738.easyarmorstands.session.context.ClickContextImpl;
import me.m56738.easyarmorstands.session.context.LayerContextImpl;
import me.m56738.easyarmorstands.session.context.LayerContextImpl.ButtonEntry;
import me.m56738.easyarmorstands.session.context.LayerContextImpl.InputEntry;
import me.m56738.easyarmorstands.shape.ShapeManager;
import me.m56738.easyarmorstands.util.Util;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.title.Title;
import net.kyori.adventure.title.TitlePart;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnmodifiableView;
import org.joml.Math;
import org.joml.Matrix4dc;
import org.joml.Vector2dc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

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
import java.util.stream.Collectors;

public final class SessionImpl implements Session {
    private static final Title.Times titleTimes = Title.Times.times(Duration.ZERO, Duration.ofSeconds(2), Duration.ofSeconds(1));
    private final LinkedList<Layer> layerStack = new LinkedList<>();
    // Each time a layer is pushed, it draws in a new scope, so it never takes over the shapes of another layer
    private final Map<Layer, ScopeKey> layerScopes = new IdentityHashMap<>();
    private final EasyArmorStandsCommon eas;
    private final SessionSnapper snapper;
    private final ShapeManager shapes;
    private final ButtonProvider buttonProvider = new ButtonProviderImpl(this);
    private final ToolHandleProvider toolHandleProvider = new ToolHandleProviderImpl(this);
    private final LayerProvider layerProvider;
    private final InputProvider inputProvider;
    private final List<Input> inputs = new ArrayList<>();
    private PlatformPlayer player;
    private int clickTicks = 5;
    private boolean valid = true;
    private Component currentTitle = Component.empty();
    private Component currentSubtitle = Component.empty();
    private Component currentActionBar = Component.empty();
    private int overlayTicks;
    private boolean toolRequired;
    private Category inputCategory = Category.PRIMARY;
    private boolean hasSecondaryInputs;
    private @Nullable EyeRay eyeRay;

    public SessionImpl(EasyArmorStandsCommon eas, PlatformPlayer player) {
        this.eas = eas;
        this.player = player;
        this.snapper = new SessionSnapper(player);
        this.shapes = new ShapeManager(eas.shapeProviderFactory().get().createShapeProvider(player));
        this.layerProvider = new LayerProviderImpl(eas, this);
        this.inputProvider = new InputProviderImpl(eas, this);
    }

    @Override
    public Layer getLayer() {
        return layerStack.peek();
    }

    public @UnmodifiableView List<Layer> getLayerStack() {
        return Collections.unmodifiableList(layerStack);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends Layer> @Nullable T findLayer(@NotNull Class<T> type) {
        for (Layer layer : layerStack) {
            if (type.isAssignableFrom(layer.getClass())) {
                return (T) layer;
            }
        }
        return null;
    }

    @Override
    public double getScale(Vector3dc position) {
        EasConfig config = eas.getConfiguration();
        Vector3dc eyePosition = player.eyeLocation().position();
        double minDistance = config.editor.scale.minDistance;
        double maxDistance = config.editor.scale.maxDistance;
        if (maxDistance <= minDistance) {
            return 1;
        }
        double distance = Math.clamp(minDistance, maxDistance, eyePosition.distance(position));
        return distance / minDistance;
    }

    @Override
    public void pushLayer(@NotNull Layer layer) {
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
    public void returnToLayer(@NotNull Layer target) {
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

        if (hasClickCooldown(context.type()) && clickTicks > 0) {
            return true;
        }
        clickTicks = 5;

        eyeRay = createEyeRay();
        if (layer.onClick(context)) {
            return true;
        }

        for (Input input : inputs) {
            if (input.category() == inputCategory && input.clickType() == context.type()) {
                input.execute(context);
                return true;
            }
        }

        return context.type() != ClickContext.Type.DROP;
    }

    @Override
    public Element getElement() {
        for (Layer layer : layerStack) {
            if (layer instanceof ElementLayer) {
                return ((ElementLayer) layer).getElement();
            }
        }
        return null;
    }

    @Override
    public @NotNull List<Element> getElements() {
        for (Layer layer : layerStack) {
            if (layer instanceof ElementLayer) {
                return Collections.singletonList(((ElementLayer) layer).getElement());
            } else if (layer instanceof GroupRootLayer) {
                return ((GroupRootLayer) layer).getGroup().getMembers().stream().map(GroupMember::getElement).collect(Collectors.toList());
            }
        }
        return Collections.emptyList();
    }

    boolean update() {
        if (clickTicks > 0) {
            clickTicks--;
        }

        while (!layerStack.isEmpty() && !layerStack.peek().isValid()) {
            popLayer();
        }

        eyeRay = createEyeRay();

        Layer currentLayer = layerStack.peek();
        for (Layer layer : new ArrayList<>(layerStack)) {
            if (layer != currentLayer) {
                layer.update(new LayerContextImpl(shapes, layerScopes.get(layer), false));
            }
        }
        LayerContextImpl context = new LayerContextImpl(shapes, currentLayer != null ? layerScopes.get(currentLayer) : null, true);
        if (currentLayer != null) {
            currentLayer.update(context);
        }

        ButtonEntry focusedButton = null;
        Vector3dc focusedCursor = null;
        int bestPriority = Integer.MIN_VALUE;
        double bestDistance = Double.POSITIVE_INFINITY;
        EyeRay ray = eyeRay();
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
                public Vector3dc cursor() {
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

        hasSecondaryInputs = false;
        for (Input input : inputs) {
            if (input.category() == Category.SECONDARY) {
                hasSecondaryInputs = true;
                break;
            }
        }

        inputCategory = Category.PRIMARY;
        if (player.isSneaking() && hasSecondaryInputs) {
            inputCategory = Category.SECONDARY;
        }

        Set<Input> availableInputs = new HashSet<>();
        Component pendingActionBar = createActionBar(context.getActionBar(), availableInputs);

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

        shapes.apply();

        updateOverlay(context.getTitle(), pendingSubtitle, pendingActionBar);

        return player.isValid();
    }

    private void updateOverlay(Component pendingTitle, Component pendingSubtitle, Component pendingActionBar) {
        // Resend everything once per second
        // Send changes immediately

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

    private Component createActionBar(Component value, Set<Input> availableInputs) {
        InputHintsConfig config = eas.getConfiguration().editor.inputHints;
        if (!config.enabled) {
            return value;
        }

        TextComponent.Builder builder = Component.text();
        builder.append(value);

        EnumSet<ClickContext.Type> seen = EnumSet.noneOf(ClickContext.Type.class);
        for (Input input : inputs) {
            if (input.category() != inputCategory) {
                continue;
            }

            ClickContext.Type clickType = input.clickType();
            if (seen.add(clickType)) {
                availableInputs.add(input);
                builder.append(createInput(config, getKey(config, clickType), input.name(), input.style()));
            }
        }

        if (inputCategory == Category.PRIMARY && hasSecondaryInputs) {
            builder.append(createInput(config, config.sneakKey, Component.translatable("easyarmorstands.input.more"), Style.style(NamedTextColor.GRAY)));
        }

        return builder.build();
    }

    private Component createInput(InputHintsConfig config, Component key, Component input, Style style) {
        TagResolver resolver = TagResolver.builder()
                .tag("key", Tag.selfClosingInserting(key))
                .tag("input", Tag.selfClosingInserting(input))
                .build();
        return EasyArmorStandsCommon.miniMessage().deserialize(config.format, resolver).applyFallbackStyle(style);
    }

    private Component getKey(InputHintsConfig config, ClickContext.Type type) {
        if (type == ClickContext.Type.LEFT_CLICK) {
            return config.leftClickKey;
        } else if (type == ClickContext.Type.RIGHT_CLICK) {
            return config.rightClickKey;
        } else if (type == ClickContext.Type.SWAP_HANDS) {
            return config.swapHandsKey;
        } else if (type == ClickContext.Type.DROP) {
            return config.dropKey;
        }
        return Component.empty();
    }

    void stop() {
        closeLayers();
        player.clearTitle();
        player.sendActionBar(Component.empty());
        shapes.clear();
        valid = false;
    }

    public double getRange() {
        return eas.getConfiguration().editor.button.range;
    }

    public double getLookThreshold() {
        return eas.getConfiguration().editor.button.threshold;
    }

    public boolean isValid() {
        return valid;
    }

    public void setPlayer(PlatformPlayer player) {
        this.player = player;
    }

    @Override
    public @NotNull PlatformPlayer player() {
        return player;
    }

    @Override
    public @NotNull PropertyContainer properties(@NotNull Element element) {
        return new TrackedPropertyContainer(eas, element, player);
    }

    @Override
    public @NotNull EyeRay eyeRay() {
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
    public @NotNull EyeRay eyeRay(@NotNull Vector2dc cursor) {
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
    public @NotNull ButtonProvider buttonProvider() {
        return buttonProvider;
    }

    @Override
    public @NotNull ToolHandleProvider toolHandleProvider() {
        return toolHandleProvider;
    }

    @Override
    public @NotNull LayerProvider layerProvider() {
        return layerProvider;
    }

    @Override
    public @NotNull InputProvider inputProvider() {
        return inputProvider;
    }

    @Override
    public @NotNull SessionSnapper snapper() {
        return snapper;
    }

    @Override
    public @NotNull ElementSelector createElementSelector(@NotNull SelectableElement element, @NotNull Button button) {
        return new ButtonElementSelector(this, element, button);
    }

    public boolean isToolRequired() {
        return toolRequired;
    }

    public void setToolRequired(boolean toolRequired) {
        this.toolRequired = toolRequired;
    }
}
