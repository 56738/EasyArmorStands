package me.m56738.easyarmorstands.api.editor.layer;

import me.m56738.easyarmorstands.api.transaction.ChangeException;

public interface ResettableLayer extends Layer {
    void reset() throws ChangeException;
}
