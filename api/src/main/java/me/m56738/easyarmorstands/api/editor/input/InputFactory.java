package me.m56738.easyarmorstands.api.editor.input;

import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.element.Element;
import org.jetbrains.annotations.ApiStatus;

import java.util.function.Supplier;

@ApiStatus.NonExtendable
public interface InputFactory {
    Input returnInput();

    Input openElementMenuInput(Element element);

    Input selectElementInput(Element element, Supplier<Layer> layerSupplier);

    Input selectLayerInput(Supplier<Layer> layerSupplier);
}
