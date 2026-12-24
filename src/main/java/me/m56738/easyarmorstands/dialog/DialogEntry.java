package me.m56738.easyarmorstands.dialog;

import me.m56738.easyarmorstands.api.property.PropertyWriter;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.platform.dialog.DialogInput;
import me.m56738.easyarmorstands.platform.dialog.DialogInputProvider;
import me.m56738.easyarmorstands.platform.dialog.DialogResponseView;

import java.util.Collection;
import java.util.Locale;

public interface DialogEntry {
    default void populateBody(Collection<DialogBodyEntry> body) {
    }

    default void populateInputs(Collection<DialogInput> inputs, Locale locale, DialogInputProvider provider) {
    }

    default void save(PropertyWriter writer, DialogResponseView response) throws ValueChangeException {
    }
}
