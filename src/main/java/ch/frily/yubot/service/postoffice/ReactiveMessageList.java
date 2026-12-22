package ch.frily.yubot.service.postoffice;

import ch.frily.yubot.container.MessageContext;
import ch.frily.yubot.service.absence.entity.Absence;
import ch.frily.yubot.service.absence.message.AbsenceOverviewMessage;
import ch.frily.yubot.service.activemod.message.ActiveModDashboardMessage;
import ch.frily.yubot.service.forummanager.message.InterestSubmissionInfoMessage;
import ch.frily.yubot.service.postoffice.message.SayMessage;
import ch.frily.yubot.service.postoffice.repository.ReactiveMessageRepository;
import ch.frily.yubot.exception.ExceptionHandler;
import ch.frily.yubot.exception.ThrowingConsumer;
import ch.frily.yubot.EnvKey;
import ch.frily.yubot.service.ticket.message.TicketPanelMessage;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.reflections.Reflections.log;

/**
 * Define a dynamic message to update itself (reactive message)<br>
 * <p>
 *     <b>Define:</b>
 *     <ul>
 *         <li>Define a reactive message by creating an enum item in this class</li>
 *         <li>
 *             Define a {@link Function} that returns an instance of that given message class.<br>
 *             In this function, you can define constructor parameters or other (default) logic, using the context, to create the message instance.
 *         </li>
 *     </ul>
 * </p>
 * <p>
 *     <b>Usage:</b>
 *     <pre><code>
 *         ReactiveMessageList.<ENUM_ITEM>.update(<context>);
 *         // Example
 *         ReactiveMessageList.ABSENCES.update(ContainerContext.defaults());
 *     </code></pre>
 * </p>
 *
 */
public enum ReactiveMessageList {
            TEST_MESSAGE(
                    ctx -> {
                        return new SayMessage();
                    }
            ),
    TICKET_PANEL(
            ctx -> {
                return new TicketPanelMessage();
            }
    ),
    TEAMLIST(
            null
    ),
    ABSENCES(
            ctx -> {
                return new AbsenceOverviewMessage();
            }
    ),
    ACTIVE_MOD_DASHBOARD(
            ctx -> {
                return new ActiveModDashboardMessage();
            }
    ),
    INTEREST_FORUM_DASHBOARD(
            ctx -> {
                return new InterestSubmissionInfoMessage();
            }
    );

    private final Function<MessageContext, DynamicMessage> messageSupplier;

    ReactiveMessageList(
            Function<MessageContext, DynamicMessage> messageSupplier
    ) {
        this.messageSupplier = messageSupplier;
    }

    /**
     * Get a dynamic message by its message id
     * <p>
     *     This is used to reverse-retrieve a dynamic message, using the saved message id
     * </p>
     * @return the dynamic message
     */
    public static ReactiveMessageList getByMessageId(long messageId) throws SQLException, NullPointerException {
        ReactiveMessageRepository.DynamicMessageReference msgRef = ReactiveMessageRepository.getDynamicMessageReference(messageId);
        return valueOf(msgRef.name());
    }

    /**
     * Check if a given embed or container is a dynamic message by its registry name
     * @param registryName the registry name of the dynamic message
     * @return whether the given name matches with a registry-name or not
     */
    public static boolean isDynamic(String registryName) {
        return Arrays.stream(values())
                .anyMatch(dynamicMessage -> dynamicMessage.name().equals(registryName));
    }

    /**
     * Remember a message as a dynamic message
     * @param message the message to remember
     * @throws SQLException Database failure
     */
    public void remember(Message message) throws SQLException {
        ReactiveMessageRepository.upsertDynamicMessage(new ReactiveMessageData(name(), message));
    }

    /**
     * Update the dynamic message
     * <p>
     *     If no dynamic message could be retrieved, the reference is used to send a new message to the original channel.
     * </p>
     * @throws SQLException Database failure
     */
    public void update() throws SQLException {
        update(MessageContext.defaults());
    }

    /**
     * Update the dynamic message
     * <br>
     * If no dynamic message could be retrieved, the reference is used to send a new message to the original channel.
     * @param context the arguments the embed/container gets built with
     * @throws SQLException Database failure
     */
    public void update(MessageContext context) throws SQLException {
        ReactiveMessageRepository.DynamicMessageReference reference =
                ReactiveMessageRepository.getDynamicMessageReference(name());

        ReactiveMessageData.retrieve(reference.name(), reference.channelId(), reference.messageId())
                .thenAccept(dynamicMessage -> update(dynamicMessage, context))
                .exceptionally(exception -> {
                    sendNewMessage(reference, context);
                    return null;
                });
    }

    /**
     * Update the dynamic message
     * <p>
     *     If a message could not be found, the reference is used to send a new message to the original channel.
     * </p>
     * @param dynamicMessage the dynamic message to update
     * @param context the context that supplies the dynamic message with the required arguments
     */
    public void update(ReactiveMessageData dynamicMessage, MessageContext context) {
        dynamicMessage.message()
                .editMessage(messageSupplier.apply(context).getAsEditData())
                .queue(
                        ThrowingConsumer.wrap(null, message -> {
                            ReactiveMessageRepository.upsertDynamicMessage(new ReactiveMessageData(name(), message));
                        }),
                        exception -> {
                            ExceptionHandler.handle(exception);
                            sendNewMessage(
                                    new ReactiveMessageRepository.DynamicMessageReference(
                                            name(),
                                            dynamicMessage.message().getChannel().getIdLong(),
                                            dynamicMessage.message().getIdLong()
                                    ),
                                    context
                            );
                        }
                );
        return;
    }

    /**
     * Send a new dynamic message to the stored channel when the old message is missing or unreachable.
     * @param reference stored dynamic message reference
     * @param context arguments passed to the embed/container builder
     */
    private void sendNewMessage(ReactiveMessageRepository.DynamicMessageReference reference, MessageContext context) {
        try {
            Guild guild = EnvKey.GUILD_YUSERVER.getAsGuild();
            MessageChannel channel = (MessageChannel) guild.getGuildChannelById(reference.channelId());

            if (channel == null) {
                ExceptionHandler.handle(new IllegalStateException(
                        "Dynamic message channel " + reference.channelId() + " for " + name() + " not found."
                ));
                return;
            }

            channel.sendMessage(messageSupplier.apply(context).getAsCreateData())
                    .queue(
                            ThrowingConsumer.wrap(null, message -> ReactiveMessageRepository.upsertDynamicMessage(new ReactiveMessageData(name(), message))),
                            ExceptionHandler::handle
                    );

        } catch (Exception exception) {
            ExceptionHandler.handle(exception);
        }
    }
}