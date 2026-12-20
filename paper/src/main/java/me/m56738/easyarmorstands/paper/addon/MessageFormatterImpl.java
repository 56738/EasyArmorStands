package me.m56738.easyarmorstands.paper.addon;

import me.m56738.easyarmorstands.addon.api.MessageFormatter;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.message.MessageStyle;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;

@NullMarked
final class MessageFormatterImpl implements MessageFormatter {
    static final MessageFormatterImpl INSTANCE = new MessageFormatterImpl();

    private MessageFormatterImpl() {
    }

    @Override
    public Component success(Component message) {
        return Message.format(MessageStyle.SUCCESS, message);
    }

    @Override
    public Component warning(Component message) {
        return Message.format(MessageStyle.WARNING, message);
    }

    @Override
    public Component error(Component message) {
        return Message.format(MessageStyle.ERROR, message);
    }

    @Override
    public Component hint(Component message) {
        return Message.format(MessageStyle.HINT, message);
    }
}
