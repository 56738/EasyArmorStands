package me.m56738.easyarmorstands.editor.tool.mode;

import me.m56738.easyarmorstands.api.editor.handle.ToolHandle;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleProvider;
import me.m56738.easyarmorstands.api.editor.tool.ToolProvider;
import net.kyori.adventure.text.Component;

import java.util.List;

public interface ToolMode {
    ToolMode LOCAL = new LocalToolMode();
    ToolMode GLOBAL = new GlobalToolMode();
    ToolMode SCALE = new ScaleToolMode();

    Component name();

    /**
     * Creates the handles of this mode, or an empty list if the mode isn't available for the tools.
     */
    List<ToolHandle> createHandles(ToolHandleProvider toolHandleProvider, ToolProvider toolProvider);
}
