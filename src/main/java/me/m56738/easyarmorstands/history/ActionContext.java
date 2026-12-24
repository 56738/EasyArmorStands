package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementReference;
import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.api.transaction.ElementNotFoundException;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.property.RootProperty;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * Who performs an action, and which elements are already known.
 */
public class ActionContext {
    private final EasyArmorStandsCommon eas;
    private final @Nullable PlatformPlayer player;
    // Finding an element is expensive
    private final Map<ElementReference, Element> knownElements = new HashMap<>();

    ActionContext(EasyArmorStandsCommon eas, @Nullable PlatformPlayer player) {
        this.eas = eas;
        this.player = player;
    }

    /**
     * Null to skip all checks.
     */
    public @Nullable PlatformPlayer player() {
        return player;
    }

    /**
     * @param properties May be modified by listeners.
     */
    public void checkSpawn(ElementType type, PropertyMap properties) throws ChangeException {
        if (player != null) {
            eas.elementAccessChecker().checkSpawn(player, type, properties);
        }
    }

    public void checkDestroy(Element element) throws ChangeException {
        if (player != null) {
            eas.elementAccessChecker().checkDestroy(player, element);
        }
    }

    public <R> void checkChangeProperty(RootProperty<R> root, R oldValue, R newValue) throws ChangeException {
        if (player != null) {
            eas.elementAccessChecker().checkChangeProperty(player, root, oldValue, newValue);
        }
    }

    public boolean canCopyEntity() {
        return player == null || player.hasPermission(Permissions.COPY_ENTITY);
    }

    public Element getElement(ElementReference reference) throws ElementNotFoundException {
        Element element = knownElements.get(reference);
        if (element == null || !element.isValid()) {
            element = reference.getElement();
            if (element == null || !element.isValid()) {
                knownElements.remove(reference);
                throw new ElementNotFoundException();
            }
            knownElements.put(reference, element);
        }
        return element;
    }

    public ElementReference getReference(Element element) {
        return element.getReference(eas.getReferenceFactory());
    }

    ElementReference remember(Element element) {
        ElementReference reference = getReference(element);
        knownElements.put(reference, element);
        return reference;
    }

    void forget(ElementReference reference) {
        knownElements.remove(reference);
    }

    /**
     * The history and all open transactions will refer to the element instead of the previous reference.
     */
    public ElementReference replaceReference(ElementReference previous, Element element) {
        ElementReference reference = getReference(element);
        // Nothing else refers to pending elements
        if (!(previous instanceof PendingElementImpl)) {
            eas.historyManager().onElementReplaced(previous, reference, element);
        }
        return reference;
    }
}
