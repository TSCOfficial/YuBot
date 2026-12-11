package ch.frily.yubot.service.postoffice;

import ch.frily.yubot.container.ContainerContext;
import ch.frily.yubot.container.StaticContainerRegistry;
import ch.frily.yubot.embed.StaticEmbedRegistry;
import ch.frily.yubot.service.postoffice.message.SayMessage;
import ch.frily.yubot.service.postoffice.repository.ReactiveMessageRepository;
import ch.frily.yubot.exception.ExceptionHandler;
import ch.frily.yubot.exception.ThrowingConsumer;
import ch.frily.yubot.EnvKey;
import ch.frily.yubot.service.ticket.container.TicketPanelContainer;
import lombok.Getter;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.function.Function;

/**
 * Define a dynamic message to update itself (reactive message)
 * <br>
 * <b>Usage:</b>
 * <pre><code>
 *     ReactiveMessageList.<ENUM_ITEM>.update(<context>);
 *     // Example
 *     ReactiveMessageList.ABSENCES.update(ContainerContext.defaults());
 * </code></pre>
 */
public enum ReactiveMessageList {
            TEST_MESSAGE(
                    "say-message",
                    ctx -> {
                        return new SayMessage();
                    }
            ),
    TICKET_PANEL(
            null, null
    ),
    TEAMLIST(
            null, null
    ),
    ABSENCES(
            null, null
    ),
    ACTIVE_MOD_DASHBOARD(
            null, null
    ),
    INTEREST_FORUM_DASHBOARD(
            null, null
    );

    private final Function<ContainerContext, DynamicMessage> messageSupplier;

    ReactiveMessageList(
            String registryName,
            Function<ContainerContext, DynamicMessage> messageSupplier
    ) {
        this.messageSupplier = messageSupplier;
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
     * Get a dynamic message by its registry name
     * @param registryName the registry name of the dynamic message
     * @return get the dynamic message from the registry name
     */
    public static ReactiveMessageList fromRegistryName(String registryName) {
        return Arrays.stream(values())
                .filter(dynamicMessage -> dynamicMessage.name().equals(registryName))
                .findFirst()
                .orElse(null);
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
        update(ContainerContext.defaults());
    }

    /**
     * Update the dynamic message
     * <br>
     * If no dynamic message could be retrieved, the reference is used to send a new message to the original channel.
     * @param context the arguments the embed/container gets built with
     * @throws SQLException Database failure
     */
    public void update(ContainerContext context) throws SQLException {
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
    public void update(ReactiveMessageData dynamicMessage, ContainerContext context) {
        dynamicMessage.message()
                .editMessage(messageSupplier.apply(context).getAsEditData())
                .queue(
                        ThrowingConsumer.wrap(null, message -> ReactiveMessageRepository.upsertDynamicMessage(new ReactiveMessageData(name(), message))),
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
    private void sendNewMessage(ReactiveMessageRepository.DynamicMessageReference reference, ContainerContext context) {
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