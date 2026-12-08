package ch.frily.yubot.message;

import ch.frily.yubot.service.postoffice.repository.EphemeralMessageRepository;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.entities.Message;

import java.sql.SQLException;
import java.util.concurrent.TimeUnit;

/**
 * Manage messages
 * <p>
 *     Manages the building and scheduled deletion of messages, aswell as managing dynamic messages
 * </p>
 * @author Aliz Rose Frily
 * @since v2.7.0
 */
@Slf4j
public class MessageManager {

    private static MessageManager instance;

    public static MessageManager getInstance() {
        if (instance == null) {
            instance = new MessageManager();
        }
        return instance;
    }

    /**
     * Register a new ephemeral message
     * @param messageStructure the defined structure of the messages, that implements {@link IMessage}
     * @param originalMessage the original discord message.
     *                        This can be retrieved from a {@link net.dv8tion.jda.api.interactions.InteractionHook} using <code>.getCallbackResponse().getMessage()</code>
     */
    public void registerEphemeralMessage(IMessage messageStructure, Message originalMessage) throws SQLException {
        EphemeralMessageRepository.createEphemeralMessage(messageStructure, originalMessage);
        originalMessage.delete().queueAfter(messageStructure.deleteIn(), TimeUnit.MINUTES); // schedules the deletion for the current session
    }

    /**
     * Delete scheduled messages
     * <p>
     *     This backs the native <code>delete().queueAfter(...)</code>, to prevent remaining messages that should've been deleted
     * </p>
     */
    public void deletePendingScheduledMessages() throws SQLException {
        try {
            log.info("deleting pending messages");
            EphemeralMessageRepository.getOutdatedEphemeralMessages().forEach(ephemeralMessage -> {
                ephemeralMessage.getMessage().delete().queue();
            });
        } catch (Exception e) {
            throw new RuntimeException(e.getLocalizedMessage());
        }
    }
}
