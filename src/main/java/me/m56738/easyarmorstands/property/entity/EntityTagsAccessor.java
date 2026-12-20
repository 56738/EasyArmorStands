package me.m56738.easyarmorstands.property.entity;

import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;

public class EntityTagsAccessor implements ValueAccessor<Set<String>> {
    private final PlatformEntity entity;

    public EntityTagsAccessor(PlatformEntity entity) {
        this.entity = entity;
    }

    @Override
    public @NotNull Set<String> getValue() {
        return entity.getScoreboardTags();
    }

    @Override
    public void setValue(@NotNull Set<String> value) throws ValueChangeException {
        Set<String> currentTags = new HashSet<>(entity.getScoreboardTags());

        // handle removed tags
        for (String tag : currentTags) {
            if (!value.contains(tag)) {
                entity.removeScoreboardTag(tag);
            }
        }

        // handle added tags
        for (String tag : value) {
            if (!currentTags.contains(tag)) {
                if (!entity.addScoreboardTag(tag)) {
                    throw new ValueChangeException(Component.translatable("easyarmorstands.error.cannot-add-tag"));
                }
            }
        }
    }
}
