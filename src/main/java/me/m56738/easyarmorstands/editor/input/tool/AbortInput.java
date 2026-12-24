package me.m56738.easyarmorstands.editor.input.tool;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.editor.input.Input;
import me.m56738.easyarmorstands.api.property.Transaction;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;

public class AbortInput implements Input {
    private static final Component NAME = Component.translatable("easyarmorstands.input.tool.abort");
    private static final Style STYLE = Style.style(NamedTextColor.GRAY);
    private final Session session;
    private final Transaction transaction;

    public AbortInput(Session session, Transaction transaction) {
        this.session = session;
        this.transaction = transaction;
    }

    @Override
    public Component getName() {
        return NAME;
    }

    @Override
    public Style getStyle() {
        return STYLE;
    }

    @Override
    public ClickContext.Type getClickType() {
        return ClickContext.Type.LEFT_CLICK;
    }

    @Override
    public void execute(ClickContext context) {
        try {
            transaction.revert();
        } catch (ValueChangeException e) {
            PlatformTypes.internal(session.getPlayer()).sendMessage(Message.error(e.getReason()));
        }
        session.popLayer();
    }
}
