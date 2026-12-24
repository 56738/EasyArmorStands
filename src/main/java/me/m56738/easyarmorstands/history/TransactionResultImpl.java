package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.TransactionResult;
import me.m56738.easyarmorstands.history.action.PropertyAction;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;

class TransactionResultImpl implements TransactionResult {
    private final PropertyTypeRegistryImpl registry;
    private final Map<Element, List<PropertyAction.Change<?>>> changes;
    private final @Nullable Component customDescription;
    // Created when needed, because tools commit a nested transaction every tick and ignore its result
    private @Nullable Component description;

    TransactionResultImpl(PropertyTypeRegistryImpl registry, Map<Element, List<PropertyAction.Change<?>>> changes, @Nullable Component customDescription) {
        this.registry = registry;
        this.changes = changes;
        this.customDescription = customDescription;
    }

    Map<Element, List<PropertyAction.Change<?>>> changes() {
        return changes;
    }

    @Override
    public boolean hasChanges() {
        return !changes.isEmpty();
    }

    @Override
    public Component getDescription() {
        if (description == null) {
            description = hasChanges()
                    ? ChangeSummary.create(registry, changes.values(), customDescription)
                    : Message.component("easyarmorstands.change.nothing");
        }
        return description;
    }
}
