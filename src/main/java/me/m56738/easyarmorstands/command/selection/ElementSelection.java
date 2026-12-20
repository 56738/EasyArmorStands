package me.m56738.easyarmorstands.command.selection;

import me.m56738.easyarmorstands.api.element.Element;

import java.util.Collection;
import java.util.List;

public record ElementSelection(Collection<Element> elements) {
    public ElementSelection {
        elements = List.copyOf(elements);
    }
}
