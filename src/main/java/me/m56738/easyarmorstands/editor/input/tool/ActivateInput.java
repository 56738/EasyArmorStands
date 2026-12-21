package me.m56738.easyarmorstands.editor.input.tool;

import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.editor.input.Input;
import me.m56738.easyarmorstands.editor.layer.ScaleToolLayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;

public class ActivateInput implements Input {
    private static final Component NAME = Component.translatable("easyarmorstands.input.tool.start");
    private static final Style STYLE = Style.style(NamedTextColor.YELLOW);
    private final ScaleToolLayer layer;

    public ActivateInput(ScaleToolLayer layer) {
        this.layer = layer;
    }

    @Override
    public Component getName() {
        return NAME;
    }

    @Override
    public Style getStyle() {
        return STYLE;
    }

    @Override
    public ClickContext.Type getClickType() {
        return ClickContext.Type.RIGHT_CLICK;
    }

    @Override
    public void execute(ClickContext context) {
        layer.activate();
    }
}
