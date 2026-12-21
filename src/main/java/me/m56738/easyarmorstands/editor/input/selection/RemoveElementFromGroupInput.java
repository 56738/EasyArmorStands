package me.m56738.easyarmorstands.editor.input.selection;

import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.editor.input.Category;
import me.m56738.easyarmorstands.api.editor.input.Input;
import me.m56738.easyarmorstands.api.element.ElementDiscoveryEntry;
import me.m56738.easyarmorstands.api.element.SelectableElement;
import me.m56738.easyarmorstands.editor.layer.ElementSelectionLayerImpl;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import org.jetbrains.annotations.NotNull;

public class RemoveElementFromGroupInput implements Input {
    private static final Component NAME = Component.translatable("easyarmorstands.input.select.group.remove");
    private static final Style STYLE = Style.style(NamedTextColor.RED);
    private final ElementSelectionLayerImpl layer;
    private final ElementDiscoveryEntry discoveryEntry;
    private final SelectableElement element;

    public RemoveElementFromGroupInput(ElementSelectionLayerImpl layer, ElementDiscoveryEntry discoveryEntry, SelectableElement element) {
        this.layer = layer;
        this.discoveryEntry = discoveryEntry;
        this.element = element;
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
    public Category getCategory() {
        return Category.SECONDARY;
    }

    @Override
    public void execute(@NotNull ClickContext context) {
        layer.removeFromGroup(discoveryEntry, element);
    }
}
