package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.entity.Entity;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import org.jspecify.annotations.Nullable;

public class DefaultEntityElementProvider<E extends PlatformEntity> extends SimpleEntityElementProvider<E> {
    private final EasyArmorStandsCommon eas;

    public DefaultEntityElementProvider(EasyArmorStandsCommon eas, DefaultEntityElementType<E> type) {
        super(eas, type);
        this.eas = eas;
    }

    @Override
    public @Nullable Element getElement(Entity entity) {
        if (entity instanceof PlatformPlayer && !eas.isIgnored(PlatformTypes.internal(entity)) && !eas.getConfiguration().editor.allowPlayers) {
            return null;
        }
        return super.getElement(entity);
    }
}
