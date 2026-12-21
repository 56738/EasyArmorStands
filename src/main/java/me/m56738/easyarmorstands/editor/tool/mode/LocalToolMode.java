package me.m56738.easyarmorstands.editor.tool.mode;

import me.m56738.easyarmorstands.api.editor.handle.ToolHandle;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleProvider;
import me.m56738.easyarmorstands.api.editor.tool.ToolContext;
import me.m56738.easyarmorstands.api.editor.tool.ToolProvider;
import me.m56738.easyarmorstands.api.util.RotationProvider;
import net.kyori.adventure.text.Component;

import java.util.List;

public class LocalToolMode extends AbstractDefaultToolMode {
    private static final Component NAME = Component.translatable("easyarmorstands.node.local");

    @Override
    public Component name() {
        return NAME;
    }

    @Override
    public ToolContext createContext(ToolProvider provider) {
        return ToolContext.of(provider.getPosition(), provider.getRotation());
    }

    @Override
    public List<ToolHandle> createHandles(ToolHandleProvider toolHandleProvider, ToolProvider toolProvider) {
        if (toolProvider.getRotation() == RotationProvider.identity()) {
            return List.of();
        }
        return super.createHandles(toolHandleProvider, toolProvider);
    }
}
