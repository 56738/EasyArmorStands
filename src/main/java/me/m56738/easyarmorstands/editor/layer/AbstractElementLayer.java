package me.m56738.easyarmorstands.editor.layer;

import me.m56738.easyarmorstands.api.editor.layer.ElementLayer;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.PropertyContainer;

public abstract class AbstractElementLayer<E extends Element> implements ElementLayer {
    private final E element;

    protected AbstractElementLayer(E element) {
        this.element = element;
    }

    @Override
    public E getElement() {
        return element;
    }

    @Override
    public boolean isValid() {
        return element.isValid();
    }

    protected PropertyContainer properties() {
        return element.getProperties();
    }
}
