package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementReference;
import me.m56738.easyarmorstands.api.transaction.PendingElement;
import me.m56738.easyarmorstands.api.transaction.TransactionResult;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

class TransactionResultImpl implements TransactionResult {
    private final PropertyTypeRegistryImpl registry;
    private final TransactionRecorder recorder;
    private final @Nullable Component customDescription;
    // Created when needed, because tools commit a nested transaction every tick and ignore its result
    private @Nullable Component description;

    TransactionResultImpl(PropertyTypeRegistryImpl registry, TransactionRecorder recorder, @Nullable Component customDescription) {
        this.registry = registry;
        this.recorder = recorder;
        this.customDescription = customDescription;
    }

    @Override
    public boolean hasChanges() {
        return !recorder.isEmpty();
    }

    @Override
    public Component getDescription() {
        if (description == null) {
            description = hasChanges()
                    ? ChangeSummary.create(registry, recorder.getActions(), customDescription)
                    : Message.component("easyarmorstands.change.nothing");
        }
        return description;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <E extends Element> E getElement(PendingElement<E> pendingElement) {
        Element element = pendingElement instanceof ElementReference reference ? recorder.getSpawnedElement(reference) : null;
        if (element == null) {
            throw new IllegalArgumentException("Element was not spawned by this transaction");
        }
        return (E) element;
    }
}
