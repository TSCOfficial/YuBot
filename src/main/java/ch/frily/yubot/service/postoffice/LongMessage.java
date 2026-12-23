package ch.frily.yubot.service.postoffice;

import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.components.MessageTopLevelComponent;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.interactions.InteractionHook;
import net.dv8tion.jda.api.interactions.callbacks.IReplyCallback;
import net.dv8tion.jda.api.utils.messages.MessageCreateData;
import net.dv8tion.jda.api.utils.messages.MessageEditData;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Used for long content, that doesnt fir in a single discord-message
 * <p>
 *     This only works for componentsV2 messages. Use {@link #sendTo(MessageChannel, Consumer, Consumer)}} (or similar) to send the message to a channel.
 * </p>
 */
@Slf4j
@Deprecated
public class LongMessage extends DynamicMessage {

    /** holds the positions at where to split the messages */
    private Set<Integer> indexSplits = new HashSet<>();

    public LongMessage() {
        useComponentsV2();
    }

    @Override
    public void sendTo(MessageChannel channel, Consumer<? super Message> onSuccess, Consumer<? super Throwable> onFailure) {
        Objects.requireNonNull(channel, "channel must not be null");
        List<List<MessageTopLevelComponent>> messagesContent = splitIntoMessages();
        List<MessageCreateData> messagesData = messagesContent.stream().map(this::buildCreateData).toList();

        AtomicBoolean failedToSend = new AtomicBoolean(false);
        channel.sendMessage(messagesData.getFirst()).queue(firstMsg -> {
            for (int i = 1; i < messagesData.size(); i++) {
                channel.sendMessage(messagesData.get(i)).queue(null, _ -> failedToSend.set(true));
            }
            if (!failedToSend.get()) {
                onSuccess.accept(firstMsg);
            }
        }, onFailure);
    }

    /**
     * Edit the given message with the content of this long message.
     * <p>
     *     This edits given message with the first content section. Any other sections are sent as new messages.
     * </p>
     * @param message
     */
    @Override
    public void editFrom(Message message) {
        Objects.requireNonNull(message, "message must not be null");
        List<List<MessageTopLevelComponent>> messagesContent = splitIntoMessages();
        List<MessageCreateData> messagesData = messagesContent.stream().map(this::buildCreateData).toList();

        MessageEditData firstMessage = MessageEditData.fromCreateData(messagesData.getFirst());
        message.editMessage(firstMessage).queue(_ -> {
            for (int i = 1; i < messagesData.size(); i++) {
                message.getChannel().sendMessage(messagesData.get(i)).queue();
            }
        });
    }

    public void split() {
        indexSplits.add(getComponents().size());
    }

    private List<List<MessageTopLevelComponent>> splitIntoMessages() {
        List<List<MessageTopLevelComponent>> messagesContents = new ArrayList<>();

        int currentIndex = 0;
        for (int i = 0; i < getComponents().size(); i++) {
            if (indexSplits.contains(i)) {
                log.debug("Splitting message at index {}", i);
                messagesContents.add(getComponents().subList(currentIndex, i));
                currentIndex = i;
            }
        }
        messagesContents.add(getComponents().subList(currentIndex, getComponents().size()));
        return messagesContents;
    }


    @Override
    public void setReactiveMessage(ReactiveMessageList reactiveMessage) {
        throw new UnsupportedOperationException("LongMessage does not support reactive state");
    }

    @Override
    public void setContent(String content, Object... args) {
        throw new UnsupportedOperationException("LongMessage does not support text content");
    }

    @Override
    public void setEmbeds(List<MessageEmbed> embeds) {
        throw new UnsupportedOperationException("LongMessage does not support embeds");
    }

    @Override
    public void addEmbed(MessageEmbed embed) {
        throw new UnsupportedOperationException("LongMessage does not support embeds");
    }

    @Override
    public void setDeleteAfter(int deleteAfter, TimeUnit timeUnit) {
        throw new UnsupportedOperationException("LongMessage does not support ephemeral state");
    }

    @Override
    public void replyTo(IReplyCallback interaction, boolean ephemeral) {
        throw new UnsupportedOperationException("LongMessage does not support interactions");
    }

    @Override
    public void editFrom(InteractionHook hook) {
        throw new UnsupportedOperationException("LongMessage does not support interactions");
    }

    @Override
    public void replyTo(InteractionHook hook) {
        throw new UnsupportedOperationException("LongMessage does not support interactions");
    }
}
