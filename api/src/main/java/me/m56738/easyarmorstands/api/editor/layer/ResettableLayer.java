package me.m56738.easyarmorstands.api.editor.layer;

import me.m56738.easyarmorstands.api.property.ValueChangeException;

public interface ResettableLayer extends Layer {
    void reset() throws ValueChangeException;
}
