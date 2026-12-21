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
import me.m56738.easyarmorstands.editor.input.selection.AddElementToGroupInput;
import me.m56738.easyarmorstands.editor.input.selection.ClearGroupSelectionInput;
import me.m56738.easyarmorstands.editor.input.selection.RemoveElementFromGroupInput;
import me.m56738.easyarmorstands.editor.input.selection.SelectGroupInput;
import me.m56738.easyarmorstands.editor.input.selection.box.CancelBoxSelectionInput;
import me.m56738.easyarmorstands.editor.input.selection.box.ConfirmBoxSelectionInput;
import me.m56738.easyarmorstands.editor.input.selection.box.StartBoxSelectionInput;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.group.Group;
import me.m56738.easyarmorstands.group.layer.GroupRootLayer;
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
    private final Map<ElementDiscoveryEntry, Element> groupMembers = new LinkedHashMap<>();
    private final Map<ElementDiscoveryEntry, Element> selectionBoxMembers = new LinkedHashMap<>();
    private final Vector3d selectionBoxOrigin = new Vector3d();
    private final double selectionCursorOffset = 2.0;
    private final OpenSpawnMenuInput openSpawnMenuInput;
    private final boolean allowGroups;
    private final boolean allowSpawn;
    private @Nullable BoundingBox selectionBox;
    private boolean selectionBoxEditing;
    private double range;
    private double boxSizeLimit;
    private int buttonLimit;
    private int groupLimit;
    private int buttonCount;

    public ElementSelectionLayerImpl(EasyArmorStandsCommon eas, Session session) {
        this.session = session;
        this.accessChecker = eas.elementAccessChecker();
        this.propertyContainerFactory = eas.getPropertyContainerFactory();
        this.name = Message.component("easyarmorstands.node.select-entity");
        this.openSpawnMenuInput = new OpenSpawnMenuInput(eas, session);
        this.allowGroups = PlatformTypes.internal(session.getPlayer()).hasPermission(Permissions.GROUP);
        this.allowSpawn = PlatformTypes.internal(session.getPlayer()).hasPermission(Permissions.SPAWN);

        EditorConfig config = eas.getConfiguration().editor;
        this.range = config.selection.range;
        this.boxSizeLimit = config.selection.group.range;
        this.buttonLimit = config.discovery.limit;
        this.groupLimit = config.selection.group.limit;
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
        groupMembers.putAll(selectionBoxMembers);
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

    public void clearGroupSelection() {
        groupMembers.clear();
    }

    public void addToGroup(ElementDiscoveryEntry discoveryEntry, Element element) {
        groupMembers.put(discoveryEntry, element);
    }

    public void removeFromGroup(ElementDiscoveryEntry discoveryEntry, Element element) {
        groupMembers.remove(discoveryEntry, element);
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

        Set<ElementDiscoveryEntry> foundEntries = new HashSet<>(groupMembers.keySet());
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
                        if (groupMembers.size() + selectionBoxMembers.size() < groupLimit) {
                            selectionBoxMembers.putIfAbsent(entry.discoveryEntry, element);
                        } else {
                            break;
                        }
                        groupMembers.remove(entry.discoveryEntry);
                    }
                }
            }
            if (!selectionBoxEditing) {
                // already confirmed the box, add contained entities to the group
                groupMembers.putAll(selectionBoxMembers);
                selectionBoxMembers.clear();
            }
        }

        groupMembers.values().removeIf(e -> !e.isValid());

        if (selectionBox != null) {
            context.box()
                    .setBoundingBox(selectionBox)
                    .setColor(selectionBoxEditing ? ShapeColor.YELLOW : ShapeColor.GRAY);
        }

        if (selectionBoxEditing) {
            context.input(new ConfirmBoxSelectionInput(this));
        }
        if (!groupMembers.isEmpty()) {
            context.input(new SelectGroupInput(propertyContainerFactory, session, groupMembers.values()));
        }

        boolean groupMode = isGroupMode();
        for (Entry entry : entries.values()) {
            // Elements appear and disappear, so keep the buttons of each element in their own scope
            context.scope(entry.key, () -> entry.update(context, groupMode));
        }

        if (selectionBox != null) {
            context.input(new CancelBoxSelectionInput(this));
        }
        if (!groupMembers.isEmpty()) {
            context.input(new ClearGroupSelectionInput(this));
        }
        if (groupMembers.isEmpty() && selectionBox == null && allowSpawn) {
            context.input(openSpawnMenuInput);
        }
        if (selectionBox == null && allowGroups) {
            context.input(new StartBoxSelectionInput(this));
        }

        int groupSize = groupMembers.size() + selectionBoxMembers.size();
        if (groupSize == 0) {
            if (isButtonLimitReached()) {
                context.actionBar(Message.error("easyarmorstands.node.select-entity.limit-reached"));
            } else {
                context.actionBar(name);
            }
        } else if (groupSize == 1) {
            context.actionBar(Message.component("easyarmorstands.node.group-selected.single"));
        } else {
            Component status = Message.component("easyarmorstands.node.group-selected", Component.text(groupSize));
            if (groupSize >= groupLimit) {
                status = Message.format(MessageStyle.ERROR, status);
            }
            context.actionBar(status);
        }
    }

    private boolean isGroupMode() {
        if (!allowGroups) {
            return false;
        }
        return selectionBox != null
                || !groupMembers.isEmpty()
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
        if (!accessChecker.canEdit(PlatformTypes.internal(session.getPlayer()), element)) {
            throw new ElementSelectException(Message.component("easyarmorstands.error.cannot-edit"));
        }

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

        Group group = new Group(propertyContainerFactory, session);
        for (Element element : elements) {
            if (accessChecker.canEdit(PlatformTypes.internal(session.getPlayer()), element)) {
                group.addMember(element);
            }
        }
        if (!group.isValid()) {
            throw new ElementSelectException(Message.component("easyarmorstands.error.cannot-edit"));
        }

        session.returnToLayer(this);
        session.pushLayer(new GroupRootLayer(group));
    }

    private static class Entry {
        protected final ElementDiscoveryEntry discoveryEntry;
        private final ScopeKey key = ScopeKey.unique("element selection entry");

        private Entry(ElementDiscoveryEntry discoveryEntry) {
            this.discoveryEntry = discoveryEntry;
        }

        public void update(LayerContext context, boolean groupMode) {
        }
    }

    private class ElementEntry extends Entry {
        private final Element element;
        private final ElementSelector selector;
        private final ButtonHandler groupHandler;

        private ElementEntry(ElementDiscoveryEntry discoveryEntry, Element element) {
            super(discoveryEntry);
            this.element = element;
            this.selector = element.createSelector(session);
            this.groupHandler = new GroupButtonHandler(discoveryEntry, element);
        }

        @Override
        public void update(LayerContext context, boolean groupMode) {
            selector.update(new ElementSelectionContextImpl(context, groupMode, groupHandler));
        }
    }

    private class GroupButtonHandler implements ButtonHandler {
        private final ElementDiscoveryEntry entry;
        private final Element element;
        private final AddElementToGroupInput addToGroupInput;
        private final RemoveElementFromGroupInput removeFromGroupInput;

        private GroupButtonHandler(ElementDiscoveryEntry entry, Element element) {
            this.entry = entry;
            this.element = element;
            this.addToGroupInput = new AddElementToGroupInput(ElementSelectionLayerImpl.this, entry, element);
            this.removeFromGroupInput = new RemoveElementFromGroupInput(ElementSelectionLayerImpl.this, entry, element);
        }

        @Override
        public void onUpdate(ButtonHandlerContext context) {
            if (selectionBoxEditing) {
                return;
            }
            if (!groupMembers.containsKey(entry)) {
                if (groupMembers.size() < groupLimit) {
                    context.addInput(addToGroupInput);
                }
            } else {
                context.addInput(removeFromGroupInput);
            }
        }

        @Override
        public Component getName() {
            return element.getName();
        }

        @Override
        public boolean isSelected() {
            return groupMembers.containsKey(entry) || selectionBoxMembers.containsKey(entry);
        }
    }
}
