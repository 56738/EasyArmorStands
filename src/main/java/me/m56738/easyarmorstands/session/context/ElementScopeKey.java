package me.m56738.easyarmorstands.session.context;

import me.m56738.easyarmorstands.api.editor.context.ScopeKey;
import me.m56738.easyarmorstands.api.element.Element;

/**
 * Identifies a scope which belongs to an element. Shapes in the scope move in sync with the element.
 * <p>
 * Only equal to itself, like {@link ScopeKey#unique()}.
 */
public final class ElementScopeKey implements ScopeKey {
    private final Element element;

    public ElementScopeKey(Element element) {
        this.element = element;
    }

    public Element getElement() {
        return element;
    }
}
