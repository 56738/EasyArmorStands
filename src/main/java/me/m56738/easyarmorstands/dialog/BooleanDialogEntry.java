package me.m56738.easyarmorstands.dialog;

import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyWriter;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.platform.dialog.DialogInput;
import me.m56738.easyarmorstands.platform.dialog.DialogInputProvider;
import me.m56738.easyarmorstands.platform.dialog.DialogResponseView;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.translation.GlobalTranslator;

import java.util.Collection;
import java.util.Locale;

public class BooleanDialogEntry implements DialogEntry {
    private final String key;
    private final Component name;
    private final Property<Boolean> property;

    public BooleanDialogEntry(String key, Component name, Property<Boolean> property) {
        this.key = key;
        this.name = name;
        this.property = property;
    }

    @Override
    public void populateInputs(Collection<DialogInput> inputs, Locale locale, DialogInputProvider provider) {
        Component label = GlobalTranslator.render(name, locale);
        inputs.add(provider.createBoolean(key, label, property.getValue()));
    }

    @Override
    public void save(PropertyWriter writer, DialogResponseView response) throws ValueChangeException {
        Boolean value = response.getBoolean(key);
        if (value != null) {
            writer.set(property, value);
        }
    }
}
