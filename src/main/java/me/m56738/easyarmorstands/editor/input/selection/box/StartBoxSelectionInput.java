package me.m56738.easyarmorstands.editor.input.selection.box;

import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.editor.input.InputCategory;
import me.m56738.easyarmorstands.api.editor.input.Input;
import me.m56738.easyarmorstands.editor.layer.ElementSelectionLayerImpl;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;

public class StartBoxSelectionInput implements Input {
    private static final Component NAME = Component.translatable("easyarmorstands.input.select.box");
    private static final Style STYLE = Style.style(NamedTextColor.AQUA);
    private final ElementSelectionLayerImpl layer;

    public StartBoxSelectionInput(ElementSelectionLayerImpl layer) {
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
    public InputCategory getCategory() {
        return InputCategory.SECONDARY;
    }

    @Override
    public void execute(ClickContext context) {
        layer.startBoxSelection();
    }
}
