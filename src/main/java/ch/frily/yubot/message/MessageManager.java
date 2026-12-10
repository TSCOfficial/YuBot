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
     * <p>
     *     To register an ephemeral Message, use the {@link DynamicMessage} implementation and send it.
     *     Then execute this method using the callback ({@link Message} or {@link net.dv8tion.jda.api.interactions.InteractionHook})<br>
     *     <pre><code>
     *         MyMessage message = new MyMessage();
     *         event.reply(message.build().asCreate()).queue(hook -> {
     *             registerEphemeralMessage(message, hook.getCallbackResponse().getMessage());
     *         }
     *     </code></pre>
     * </p>
     * @param messageStructure the defined structure of the messages, that implements {@link DynamicMessage}
     * @param originalMessage the original discord message.
     *                        This can be retrieved from a {@link net.dv8tion.jda.api.interactions.InteractionHook} using <code>.getCallbackResponse().getMessage()</code>
     */
    public void registerEphemeralMessage(DynamicMessage messageStructure, Message originalMessage) {
        try {
            EphemeralMessageRepository.createEphemeralMessage(messageStructure, originalMessage);
            originalMessage.delete().queueAfter(messageStructure.getDeleteAfter(), TimeUnit.MINUTES); // schedules the deletion for the current session
        } catch (SQLException e) {
            log.info("Could not register ephemeral message '{}'", messageStructure.getId());
        }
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
            log.info(e.getLocalizedMessage());
        }
    }
}
