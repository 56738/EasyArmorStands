package me.m56738.easyarmorstands.editor.input.selection.box;

import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.editor.input.Input;
import me.m56738.easyarmorstands.editor.layer.ElementSelectionLayerImpl;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import org.jetbrains.annotations.NotNull;

public class ConfirmBoxSelectionInput implements Input {
    private static final Component NAME = Component.translatable("easyarmorstands.input.select.box.confirm");
    private static final Style STYLE = Style.style(NamedTextColor.AQUA);
    private final ElementSelectionLayerImpl layer;

    public ConfirmBoxSelectionInput(ElementSelectionLayerImpl layer) {
        this.layer = layer;
    }

    @Override
    public @NotNull Component getName() {
        return NAME;
    }

    @Override
    public @NotNull Style getStyle() {
        return STYLE;
    }

    @Override
    public ClickContext.@NotNull Type getClickType() {
        return ClickContext.Type.RIGHT_CLICK;
    }

    @Override
    public void execute(@NotNull ClickContext context) {
        layer.finishBoxSelection();
    }
}
