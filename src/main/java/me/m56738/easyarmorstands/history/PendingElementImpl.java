package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementReference;
import me.m56738.easyarmorstands.api.transaction.PendingElement;
import org.jspecify.annotations.Nullable;

final class PendingElementImpl implements PendingElement<Element>, ElementReference {
    @Override
    public @Nullable Element getElement() {
        return null;
    }
}
