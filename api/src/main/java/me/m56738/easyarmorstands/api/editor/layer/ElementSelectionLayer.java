package me.m56738.easyarmorstands.api.editor.layer;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementDiscoveryEntry;
import me.m56738.easyarmorstands.api.element.ElementDiscoverySource;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

@ApiStatus.NonExtendable
public interface ElementSelectionLayer extends Layer {
    double getRange();

    void setRange(double range);

    void addSource(ElementDiscoverySource source);

    void removeSource(ElementDiscoverySource source);

    void refreshEntry(ElementDiscoveryEntry entry);

    @Unmodifiable
    Iterable<ElementDiscoverySource> getSources();

    boolean selectElement(Element element);

    boolean selectElements(List<? extends Element> elements);
}
