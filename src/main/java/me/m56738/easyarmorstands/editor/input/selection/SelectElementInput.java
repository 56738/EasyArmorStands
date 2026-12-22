package me.m56738.easyarmorstands.editor.input.selection;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementSelectException;
import me.m56738.easyarmorstands.editor.input.SelectLayerInput;
import me.m56738.easyarmorstands.editor.layer.LayerFactory;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;

public class SelectElementInput extends SelectLayerInput {
    private final EasyArmorStandsCommon eas;
    private final Session session;
    private final Element element;

    public SelectElementInput(EasyArmorStandsCommon eas, Session session, Element element, LayerFactory layerFactory) {
        super(session, layerFactory);
        this.eas = eas;
        this.session = session;
        this.element = element;
    }

    @Override
    public void execute(ClickContext context) {
        PlatformPlayer player = PlatformTypes.internal(session.getPlayer());
        try {
            eas.elementAccessChecker().checkEdit(player, element);
        } catch (ElementSelectException e) {
            player.sendMessage(Message.error(e.getReason()));
            return;
        }
        super.execute(context);
    }
}
