package me.m56738.easyarmorstands.editor.input.selection;

import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.editor.input.InputCategory;
import me.m56738.easyarmorstands.api.editor.input.Input;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementDiscoveryEntry;
import me.m56738.easyarmorstands.editor.layer.ElementSelectionLayerImpl;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;

public class RemoveFromMultiSelectInput implements Input {
    private static final Component NAME = Component.translatable("easyarmorstands.input.select.multiple.remove");
    private static final Style STYLE = Style.style(NamedTextColor.RED);
    private final ElementSelectionLayerImpl layer;
    private final ElementDiscoveryEntry discoveryEntry;
    private final Element element;

    public RemoveFromMultiSelectInput(ElementSelectionLayerImpl layer, ElementDiscoveryEntry discoveryEntry, Element element) {
        this.layer = layer;
        this.discoveryEntry = discoveryEntry;
        this.element = element;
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
        layer.removeFromMultiSelect(discoveryEntry, element);
    }
}
