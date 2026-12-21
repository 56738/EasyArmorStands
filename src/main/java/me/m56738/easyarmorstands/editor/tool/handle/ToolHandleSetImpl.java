package me.m56738.easyarmorstands.editor.tool.handle;

import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.context.ScopeKey;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandle;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleSet;
import me.m56738.easyarmorstands.api.editor.input.Input;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import org.jspecify.annotations.NullMarked;

import java.util.List;

@NullMarked
public class ToolHandleSetImpl implements ToolHandleSet {
    private final List<Mode> modes;
    private final Input switchInput = new SwitchModeInput();
    private int index;

    public ToolHandleSetImpl(List<Mode> modes) {
        this.modes = List.copyOf(modes);
    }

    @Override
    public void update(LayerContext context) {
        if (modes.isEmpty()) {
            return;
        }
        Mode mode = modes.get(index);
        // Separate scopes, so the handles of different modes don't take over each other's shapes
        context.scope(mode.scope(), () -> {
            for (ToolHandle handle : mode.handles()) {
                handle.update(context);
            }
        });
        if (modes.size() > 1) {
            context.input(switchInput);
        }
    }

    public record Mode(Component name, List<ToolHandle> handles, ScopeKey scope) {
        public Mode(Component name, List<ToolHandle> handles) {
            this(name, List.copyOf(handles), ScopeKey.unique("tool mode"));
        }
    }

    private class SwitchModeInput implements Input {
        private static final Style STYLE = Style.style(NamedTextColor.AQUA);

        @Override
        public Component getName() {
            return modes.get(index).name();
        }

        @Override
        public Style getStyle() {
            return STYLE;
        }

        @Override
        public ClickContext.Type getClickType() {
            return ClickContext.Type.DROP;
        }

        @Override
        public void execute(ClickContext context) {
            index = (index + 1) % modes.size();
        }
    }
}
