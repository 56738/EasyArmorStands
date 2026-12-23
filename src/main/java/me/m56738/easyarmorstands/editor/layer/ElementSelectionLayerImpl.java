package me.m56738.easyarmorstands.editor.layer;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.editor.EyeRay;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.ButtonHandler;
import me.m56738.easyarmorstands.api.editor.button.ButtonHandlerContext;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.context.ScopeKey;
import me.m56738.easyarmorstands.api.editor.layer.ElementSelectionLayer;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementDiscoveryEntry;
import me.m56738.easyarmorstands.api.element.ElementDiscoverySource;
import me.m56738.easyarmorstands.api.element.ElementSelectException;
import me.m56738.easyarmorstands.api.element.ElementSelector;
import me.m56738.easyarmorstands.api.property.PropertyContainerFactory;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.util.BoundingBox;
import me.m56738.easyarmorstands.config.EditorConfig;
import me.m56738.easyarmorstands.editor.input.OpenSpawnMenuInput;
import me.m56738.easyarmorstands.editor.input.selection.AddToMultiSelectInput;
import me.m56738.easyarmorstands.editor.input.selection.ClearMultiSelectInput;
import me.m56738.easyarmorstands.editor.input.selection.RemoveFromMultiSelectInput;
import me.m56738.easyarmorstands.editor.input.selection.SelectMultipleInput;
import me.m56738.easyarmorstands.editor.input.selection.box.CancelBoxSelectionInput;
import me.m56738.easyarmorstands.editor.input.selection.box.ConfirmBoxSelectionInput;
import me.m56738.easyarmorstands.editor.input.selection.box.StartBoxSelectionInput;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.multi.layer.MultiElementLayer;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.message.MessageStyle;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Unmodifiable;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ElementSelectionLayerImpl implements ElementSelectionLayer {
    private final Session session;
    private final ElementAccessChecker accessChecker;
    private final PropertyContainerFactory propertyContainerFactory;
    private final Map<ElementDiscoveryEntry, Entry> entries = new HashMap<>();
    private final Component name;
    private final Set<ElementDiscoverySource> sources = new LinkedHashSet<>();
    private final Map<ElementDiscoveryEntry, Element> multiSelectMembers = new LinkedHashMap<>();
    private final Map<ElementDiscoveryEntry, Element> selectionBoxMembers = new LinkedHashMap<>();
    private final Vector3d selectionBoxOrigin = new Vector3d();
    private final double selectionCursorOffset = 2.0;
    private final OpenSpawnMenuInput openSpawnMenuInput;
    private final boolean allowMultiSelect;
    private final boolean allowSpawn;
    private @Nullable BoundingBox selectionBox;
    private boolean selectionBoxEditing;
    private double range;
    private final double boxSizeLimit;
    private final int buttonLimit;
    private final int multiSelectLimit;
    private int buttonCount;

    public ElementSelectionLayerImpl(EasyArmorStandsCommon eas, Session session) {
        this.session = session;
        this.accessChecker = eas.elementAccessChecker();
        this.propertyContainerFactory = eas.getPropertyContainerFactory();
        this.name = Message.component("easyarmorstands.node.select-entity");
        this.openSpawnMenuInput = new OpenSpawnMenuInput(eas, session);
        this.allowMultiSelect = PlatformTypes.internal(session.getPlayer()).hasPermission(Permissions.EDIT_MULTIPLE);
        this.allowSpawn = PlatformTypes.internal(session.getPlayer()).hasPermission(Permissions.SPAWN);

        EditorConfig config = eas.getConfiguration().editor;
        this.range = config.selection.range;
        this.boxSizeLimit = config.selection.multiple.range;
        this.buttonLimit = config.discovery.limit;
        this.multiSelectLimit = config.selection.multiple.limit;
    }

    @Override
    public double getRange() {
        return range;
    }

    @Override
    public void setRange(double range) {
        this.range = range;
    }

    @Override
    public void addSource(ElementDiscoverySource source) {
        sources.add(source);
    }

    @Override
    public void removeSource(ElementDiscoverySource source) {
        sources.remove(source);
    }

    @Override
    public @Unmodifiable Iterable<ElementDiscoverySource> getSources() {
        return Set.copyOf(sources);
    }

    public void startBoxSelection() {
        selectionBoxOrigin.set(session.getEyeRay().point(selectionCursorOffset));
        selectionBox = BoundingBox.of(selectionBoxOrigin);
        selectionBoxEditing = true;
    }

    public void finishBoxSelection() {
        selectionBoxEditing = false;
        multiSelectMembers.putAll(selectionBoxMembers);
        selectionBoxMembers.clear();
        // keep box visible
    }

    public void cancelBoxSelection() {
        if (selectionBox == null) {
            return;
        }
        selectionBoxEditing = false;
        selectionBox = null;
        selectionBoxMembers.clear();
    }

    public void clearMultiSelect() {
        multiSelectMembers.clear();
    }

    public void addToMultiSelect(ElementDiscoveryEntry discoveryEntry, Element element) {
        multiSelectMembers.put(discoveryEntry, element);
    }

    public void removeFromMultiSelect(ElementDiscoveryEntry discoveryEntry, Element element) {
        multiSelectMembers.remove(discoveryEntry, element);
    }

    private BoundingBox getDiscoveryBox(EyeRay eyeRay) {
        Vector3dc origin = eyeRay.origin();
        Vector3dc halfSize = new Vector3d(range);
        return BoundingBox.of(
                origin.sub(halfSize, new Vector3d()),
                origin.add(halfSize, new Vector3d()));
    }

    @Override
    public void update(LayerContext context) {
        if (!context.isActive()) {
            // Another layer was opened, discard the state
            entries.clear();
            buttonCount = 0;
            cancelBoxSelection();
            return;
        }

        if (selectionBoxEditing) {
            Vector3dc cursor = session.getEyeRay().point(selectionCursorOffset);
            selectionBox = BoundingBox.of(selectionBoxOrigin, cursor);
            Vector3d size = selectionBox.getSize(new Vector3d());
            double maxSize = size.get(size.maxComponent());
            if (maxSize > boxSizeLimit) {
                cancelBoxSelection();
            }
        }

        EyeRay eyeRay = session.getEyeRay();
        BoundingBox box = getDiscoveryBox(eyeRay);

        Set<ElementDiscoveryEntry> foundEntries = new HashSet<>(multiSelectMembers.keySet());
        for (ElementDiscoverySource source : sources) {
            source.discover(eyeRay.world(), box, foundEntries::add);
        }

        // Process removed entries
        for (Iterator<Map.Entry<ElementDiscoveryEntry, Entry>> iterator = entries.entrySet().iterator(); iterator.hasNext(); ) {
            Map.Entry<ElementDiscoveryEntry, Entry> entry = iterator.next();
            if (!foundEntries.contains(entry.getKey())) {
                removeEntry(entry.getValue());
                iterator.remove();
            }
        }

        // Process added entries
        for (ElementDiscoveryEntry entry : foundEntries) {
            if (isButtonLimitReached()) {
                break;
            }
            entries.computeIfAbsent(entry, this::addEntry);
        }

        if (selectionBox != null) {
            selectionBoxMembers.values().removeIf(e -> !e.isValid() || !e.getBoundingBox().overlaps(selectionBox));
            for (Entry entry : entries.values()) {
                if (entry instanceof ElementEntry elementEntry) {
                    Element element = elementEntry.element;
                    if (element.getBoundingBox().overlaps(selectionBox)) {
                        if (multiSelectMembers.size() + selectionBoxMembers.size() < multiSelectLimit) {
                            selectionBoxMembers.putIfAbsent(entry.discoveryEntry, element);
                        } else {
                            break;
                        }
                        multiSelectMembers.remove(entry.discoveryEntry);
                    }
                }
            }
            if (!selectionBoxEditing) {
                // already confirmed the box, add contained entities to the multi-selection
                multiSelectMembers.putAll(selectionBoxMembers);
                selectionBoxMembers.clear();
            }
        }

        multiSelectMembers.values().removeIf(e -> !e.isValid());

        if (selectionBox != null) {
            context.box()
                    .setBoundingBox(selectionBox)
                    .setColor(selectionBoxEditing ? ShapeColor.YELLOW : ShapeColor.GRAY);
        }

        if (selectionBoxEditing) {
            context.input(new ConfirmBoxSelectionInput(this));
        }
        if (!multiSelectMembers.isEmpty()) {
            context.input(new SelectMultipleInput(this, session, multiSelectMembers.values()));
        }

        boolean multiSelectMode = isMultiSelectMode();
        for (Entry entry : entries.values()) {
            // Elements appear and disappear, so keep the buttons of each element in their own scope
            context.scope(entry.key, () -> entry.update(context, multiSelectMode));
        }

        if (selectionBox != null) {
            context.input(new CancelBoxSelectionInput(this));
        }
        if (!multiSelectMembers.isEmpty()) {
            context.input(new ClearMultiSelectInput(this));
        }
        if (multiSelectMembers.isEmpty() && selectionBox == null && allowSpawn) {
            context.input(openSpawnMenuInput);
        }
        if (selectionBox == null && allowMultiSelect) {
            context.input(new StartBoxSelectionInput(this));
        }

        int multiSelectSize = multiSelectMembers.size() + selectionBoxMembers.size();
        if (multiSelectSize == 0) {
            if (isButtonLimitReached()) {
                context.actionBar(Message.error("easyarmorstands.node.select-entity.limit-reached"));
            } else {
                context.actionBar(name);
            }
        } else if (multiSelectSize == 1) {
            context.actionBar(Message.component("easyarmorstands.node.selected-entity"));
        } else {
            Component status = Message.component("easyarmorstands.node.selected-entities", Component.text(multiSelectSize));
            if (multiSelectSize >= multiSelectLimit) {
                status = Message.format(MessageStyle.ERROR, status);
            }
            context.actionBar(status);
        }
    }

    private boolean isMultiSelectMode() {
        if (!allowMultiSelect) {
            return false;
        }
        return selectionBox != null
                || !multiSelectMembers.isEmpty()
                || PlatformTypes.internal(session.getPlayer()).isSneaking();
    }

    private boolean isButtonLimitReached() {
        return buttonLimit > 0 && buttonCount >= buttonLimit;
    }

    public void refresh() {
        List<ElementDiscoveryEntry> savedEntries = new ArrayList<>(entries.keySet());
        entries.values().forEach(this::removeEntry);
        entries.clear();
        for (ElementDiscoveryEntry entry : savedEntries) {
            entries.put(entry, addEntry(entry));
        }
    }

    @Override
    public void refreshEntry(ElementDiscoveryEntry entry) {
        entries.computeIfPresent(entry, (e, elementEntry) -> {
            removeEntry(elementEntry);
            return addEntry(e);
        });
    }

    private Entry addEntry(ElementDiscoveryEntry entry) {
        Element element = entry.getElement();
        if (element == null || !accessChecker.canDiscover(PlatformTypes.internal(session.getPlayer()), element)) {
            return new Entry(entry);
        }
        buttonCount++;
        return new ElementEntry(entry, element);
    }

    private void removeEntry(Entry entry) {
        if (entry instanceof ElementEntry) {
            buttonCount--;
        }
    }

    @Override
    public boolean isValid() {
        return true;
    }

    @Override
    public void selectElement(Element element) throws ElementSelectException {
        accessChecker.checkEdit(PlatformTypes.internal(session.getPlayer()), element);

        Layer layer = element.createLayer(session);
        session.returnToLayer(this);
        session.pushLayer(layer);
    }

    @Override
    public void selectElements(List<? extends Element> elements) throws ElementSelectException {
        if (elements.size() == 1) {
            selectElement(elements.getFirst());
            return;
        }

        List<Element> editable = new ArrayList<>(elements.size());
        for (Element element : elements) {
            if (accessChecker.canEdit(PlatformTypes.internal(session.getPlayer()), element)) {
                editable.add(element);
            }
        }
        if (editable.isEmpty()) {
            throw new ElementSelectException(Message.component("easyarmorstands.error.cannot-edit"));
        }

        session.returnToLayer(this);
        session.pushLayer(new MultiElementLayer(session, propertyContainerFactory, editable));
    }

    private static class Entry {
        protected final ElementDiscoveryEntry discoveryEntry;
        private final ScopeKey key = ScopeKey.unique("element selection entry");

        private Entry(ElementDiscoveryEntry discoveryEntry) {
            this.discoveryEntry = discoveryEntry;
        }

        public void update(LayerContext context, boolean multiSelectMode) {
        }
    }

    private class ElementEntry extends Entry {
        private final Element element;
        private final ElementSelector selector;
        private final ButtonHandler multiSelectHandler;

        private ElementEntry(ElementDiscoveryEntry discoveryEntry, Element element) {
            super(discoveryEntry);
            this.element = element;
            this.selector = element.createSelector(session);
            this.multiSelectHandler = new MultiSelectButtonHandler(discoveryEntry, element);
        }

        @Override
        public void update(LayerContext context, boolean multiSelectMode) {
            selector.update(new ElementSelectionContextImpl(context, multiSelectMode, multiSelectHandler));
        }
    }

    private class MultiSelectButtonHandler implements ButtonHandler {
        private final ElementDiscoveryEntry entry;
        private final Element element;
        private final AddToMultiSelectInput addToMultiSelectInput;
        private final RemoveFromMultiSelectInput removeFromMultiSelectInput;

        private MultiSelectButtonHandler(ElementDiscoveryEntry entry, Element element) {
            this.entry = entry;
            this.element = element;
            this.addToMultiSelectInput = new AddToMultiSelectInput(ElementSelectionLayerImpl.this, entry, element);
            this.removeFromMultiSelectInput = new RemoveFromMultiSelectInput(ElementSelectionLayerImpl.this, entry, element);
        }

        @Override
        public void onUpdate(ButtonHandlerContext context) {
            if (selectionBoxEditing) {
                return;
            }
            if (!multiSelectMembers.containsKey(entry)) {
                if (multiSelectMembers.size() < multiSelectLimit) {
                    context.addInput(addToMultiSelectInput);
                }
            } else {
                context.addInput(removeFromMultiSelectInput);
            }
        }

        @Override
        public Component getName() {
            return element.getName();
        }

        @Override
        public boolean isSelected() {
            return multiSelectMembers.containsKey(entry) || selectionBoxMembers.containsKey(entry);
        }
    }
}
