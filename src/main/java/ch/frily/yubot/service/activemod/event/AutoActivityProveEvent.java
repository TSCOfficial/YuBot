package ch.frily.yubot.service.activemod.event;

import ch.frily.yubot.event.IEvent;
import ch.frily.yubot.service.activemod.Closure;
import ch.frily.yubot.util.Util;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.events.Event;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.io.IOException;
import java.sql.SQLException;

@Slf4j
public class AutoActivityProveEvent implements IEvent<MessageReceivedEvent> {

    private static AutoActivityProveEvent instance;

    public static AutoActivityProveEvent getInstance() {
        if (instance == null) {
            instance = new AutoActivityProveEvent();
        }
        return instance;
    }

    @Override
    public Class<? extends Event> getListenerType() {
        return MessageReceivedEvent.class;
    }

    @Override
    public <T extends Event> void execute(T event) throws SQLException, IOException {
        MessageReceivedEvent castEvent = (MessageReceivedEvent) event;
        if (Util.isActiveMod(castEvent.getMember())) {
            log.info("user is activemod");
            Closure.handleModActivity(castEvent.getMember());
        }
    }
}
