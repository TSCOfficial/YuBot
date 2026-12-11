package ch.frily.yubot.service.postoffice.event;

import ch.frily.yubot.event.IEvent;
import ch.frily.yubot.service.postoffice.repository.EphemeralMessageRepository;
import net.dv8tion.jda.api.events.Event;
import net.dv8tion.jda.api.events.message.MessageDeleteEvent;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Removes a registered ephemeral message from the database, when this message was deleted on discord
 */
public class RemoveEphemeralMessageEvent implements IEvent<MessageDeleteEvent> {
    private static RemoveEphemeralMessageEvent instance;

    public static RemoveEphemeralMessageEvent getInstance() {
        if (instance == null) {
            instance = new RemoveEphemeralMessageEvent();
        }
        return instance;
    }

    @Override
    public Class<? extends Event> getListenerType() {
        return MessageDeleteEvent.class;
    }

    @Override
    public <T extends Event> void execute(T event) throws SQLException, IOException {
        MessageDeleteEvent castEvent = (MessageDeleteEvent) event;
        EphemeralMessageRepository.deleteEphemeralMessage(castEvent.getMessageId());
    }
}
