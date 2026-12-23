package ch.frily.yubot.service.postoffice;

import ch.frily.yubot.EnvKey;
import ch.frily.yubot.container.MessageContext;
import ch.frily.yubot.exception.ExceptionHandler;
import ch.frily.yubot.util.Randomizer;
import ch.frily.yubot.util.Util;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.components.MessageTopLevelComponent;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.components.tree.MessageComponentTree;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.interactions.InteractionHook;
import net.dv8tion.jda.api.interactions.callbacks.IReplyCallback;
import net.dv8tion.jda.api.utils.FileUpload;
import net.dv8tion.jda.api.utils.messages.MessageCreateBuilder;
import net.dv8tion.jda.api.utils.messages.MessageCreateData;
import net.dv8tion.jda.api.utils.messages.MessageEditData;
import org.jetbrains.annotations.Nullable;
import org.reflections.Reflections;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Message Context superclass<br>
 * <p>
 *     Using this class, you can create dynamic messages that keep their context depending on the defined uses.<br>
 *     The possibility are:
 *     <ul>
 *         <li>Reactive message - The message updates itself</li>
 *         <li>Ephemeral message - The message deletes itself</li>
 *         <li>Paginate - Message with pagination control</li>
 *     </ul>
 * </p>
 * <p>
 *     <b>Reactive message</b><br>
 *     To set a message as reactive, use the callback from the reply/send to register it to the database
 * </p>
 *
 * @author Aliz Rose Frily
 * @since v2.7.0
 */
@Slf4j
public class DynamicMessage {

    @Getter
    private MessageContext context;

    /**
     * Dynamic Message with context
     * @param context
     */
    public DynamicMessage(MessageContext context) {
        this.context = context;
    }

    /**
     * Dynamic Message without context
     */
    public DynamicMessage() {
        this.context = MessageContext.defaults();
    }

    @Deprecated
    private enum Format {
        V1,
        V2
    }

    @Setter
    @Getter
    private String id = Randomizer.alphaNumeric(24);

    @Setter
    @Getter
    private String content;

    @Getter
    private List<MessageEmbed> embeds = new ArrayList<>();

    @Getter
    private List<MessageTopLevelComponent> components = new ArrayList<>();

    @Getter
    private List<FileUpload> files = new ArrayList<>();

    @Getter
    private List<Message.MentionType> allowedMentions = new ArrayList<>(List.of(Message.MentionType.values()));

    @Getter
    @Setter
    private boolean usingComponentsV2 = false;

    public void useComponentsV2() {
        useComponentsV2(true);
    }

    public void useComponentsV2(boolean use) {
        usingComponentsV2 = use;
    }

    /** Delete after this many minutes. Zero disables automatic deletion. */
    @Getter
    private long deleteAfter;

    /** Whether to append the private-message context footer. */
    @Getter
    @Setter
    private boolean isPrivate;

    /** Context displayed in the footer of a private message. */
    @Getter
    @Setter
    private String privateMessageContext;

    /**
     * Sets the message as reactive.
     * <p>
     *     Use the enum {@link ReactiveMessageList} to specify the type of reactive message.
     * </p>
     * */
    @Getter
    @Setter
    private ReactiveMessageList reactiveMessage;

    public boolean isReactive() {
        return reactiveMessage != null;
    }

    public void setContent(String content, Object... args) {
        this.content = content.formatted(args);
    }

    public void setEmbeds(List<MessageEmbed> embeds) {
        this.embeds = new ArrayList<>(Objects.requireNonNull(embeds, "embeds"));
    }

    public void addEmbed(MessageEmbed embed) {
        this.embeds.add(embed);
    }

    public void setComponents(List<MessageTopLevelComponent> components) {
        this.components = new ArrayList<>(Objects.requireNonNull(components, "components"));
    }

    /**
     * Can be used to set a complete component tree.
     * <p>
     *     Can be used for example disabling current message components:
     *     <pre><code>
     *         myMessage.setComponents(event.getMessage().getComponentTree().asDisabled());
     *     </code></pre>
     * </p>
     * @param componentTree
     */
    public void setComponents(MessageComponentTree componentTree) {
        Objects.requireNonNull(componentTree, "componentTree");
        this.components = new ArrayList<>(componentTree.getComponents());
    }

    public void addComponent(MessageTopLevelComponent component) {
        this.components.add(component);
    }

    public void setFiles(List<FileUpload> files) {
        this.files = new ArrayList<>(Objects.requireNonNull(files, "files"));
    }

    public void addFile(FileUpload file) {
        this.files.add(file);
    }

    public void setAllowedMentions(List<Message.MentionType> allowedMentions) {
        this.allowedMentions = new ArrayList<>(Objects.requireNonNull(allowedMentions, "allowedMentions"));
    }

    /**
     * Set the allowed mentions to none.
     */
    public void setAllowedMentions() {
        this.allowedMentions = List.of();
    }

    public void setDeleteAfter(long deleteAfter) {
        if (deleteAfter < 0) {
            throw new IllegalArgumentException("deleteAfter must not be negative");
        }
        this.deleteAfter = deleteAfter;
    }

    public void setDeleteAfter(int deleteAfter, TimeUnit timeUnit) {
        long minutes = timeUnit.toMinutes(deleteAfter);
        if (deleteAfter < 0) {
            throw new IllegalArgumentException("deleteAfter must not be negative");
        }
        this.deleteAfter = minutes;
    }

    public boolean isPaginated() {
        return false;
    }

    public boolean isEphemeral() {
        return deleteAfter > 0;
    }

    /**
     * Copies a JDA message template into this instance. This keeps templates built with JDA's
     * builders compatible with the dynamic-message metadata and send helpers.
     */
    public void setMessageData(MessageCreateData messageData) {
        Objects.requireNonNull(messageData, "messageData");
        setContent(messageData.getContent());
        setEmbeds(new ArrayList<>(messageData.getEmbeds()));
        setComponents(new ArrayList<>(messageData.getComponents()));
        setFiles(new ArrayList<>(messageData.getFiles()));
        setAllowedMentions(new ArrayList<>(messageData.getAllowedMentions()));
        setUsingComponentsV2(messageData.isUsingComponentsV2());
    }

    public MessageCreateData getAsCreateData() {
        return buildCreateData(components);
    }

    public MessageEditData getAsEditData() {
        return MessageEditData.fromCreateData(getAsCreateData());
    }

    /**
     * Build a message using the requested component format. V2 messages cannot contain a
     * traditional message body or embeds, so ambiguous combinations fail immediately.
     */
    protected MessageCreateData buildCreateData(List<MessageTopLevelComponent> messageComponents) {
        if (usingComponentsV2 && (content != null && !content.isBlank() || !embeds.isEmpty())) {
            throw new IllegalStateException("Components V2 messages cannot contain content or embeds");
        }

        MessageCreateBuilder builder = new MessageCreateBuilder()
                .setFiles(files)
                .setAllowedMentions(allowedMentions);

        if (usingComponentsV2) {
            List<MessageTopLevelComponent> renderedComponents = new ArrayList<>(messageComponents);
            appendV2Footer(renderedComponents);
            builder.setComponents(renderedComponents).useComponentsV2(true);
        } else {
            builder.setContent(appendV1Footer(content))
                    .setEmbeds(embeds)
                    .setComponents(messageComponents)
                    .useComponentsV2(false);
        }
        return builder.build();
    }

    private String appendV1Footer(String messageContent) {
        List<String> additions = new ArrayList<>();
        if (isEphemeral()) {
            additions.add(getEphemeralNotice().stripLeading());
        }
        if (isPrivate) {
            additions.add(getPrivateMessageFooter());
        }
        if (additions.isEmpty()) {
            return messageContent;
        }

        String baseContent = messageContent == null ? "" : messageContent;
        if (baseContent.isBlank()) {
            return String.join("\n", additions);
        }
        return baseContent + "\n" + String.join("\n", additions);
    }

    private void appendV2Footer(List<MessageTopLevelComponent> renderedComponents) {
        if (isEphemeral()) {
            renderedComponents.add(TextDisplay.of(getEphemeralNotice().stripLeading()));
        }
        if (isPrivate) {
            renderedComponents.add(Separator.createDivider(Separator.Spacing.SMALL));
            renderedComponents.add(TextDisplay.of(getPrivateMessageFooter()));
        }
    }

    /** Number of extra V2 components appended by ephemeral/private message decorations. */
    protected int getV2FooterComponentCount() {
        return (isEphemeral() ? 1 : 0) + (isPrivate ? 2 : 0);
    }

    private String getEphemeralNotice() {
        long deleteAt = Util.toEpochSeconds(LocalDateTime.now().plusMinutes(deleteAfter));
        return "-# Nachricht wird <t:%s:R> gelöscht.".formatted(deleteAt);
    }

    private String getPrivateMessageFooter() {
        String guildName = EnvKey.GUILD_YUSERVER.getAsGuild().getName();
        String context = privateMessageContext == null ? "" : privateMessageContext;
        return "-# <:ServerIconrund:1574129338222125287> %s ∙ %s | <t:%s:F>"
                .formatted(guildName, context, Util.toEpochSeconds(LocalDateTime.now()));
    }

    public void editFrom(Message message) {
        editFrom(message, null, null);
    }
    public void editFrom(Message message, @Nullable Consumer<? super Message> onSuccess) {
        editFrom(message, onSuccess, null);
    }
    public void editFrom(Message message, @Nullable Consumer<? super Message> onSuccess, @Nullable Consumer<? super Throwable> onFailure) {
        message.editMessage(getAsEditData()).queue(editMessage -> {
            registerSentMessage(editMessage);
            if (onSuccess != null) {
                onSuccess.accept(editMessage);
            }

        }, onFailure);
    }

    public void editFrom(InteractionHook hook) {
        hook.editOriginal(getAsEditData()).queue(this::registerSentMessage);
    }

    /** Send this message to a channel and apply its reactive/ephemeral behavior after success. */
    public void sendTo(MessageChannel channel) {
        sendTo(channel, null, null);
    }

    public void sendTo(MessageChannel channel, Consumer<? super Message> onSuccess) {
        sendTo(channel, onSuccess, null);
    }
    /** Send this message and invoke callbacks after the message has been recorded. */
    public void sendTo(MessageChannel channel, Consumer<? super Message> onSuccess, Consumer<? super Throwable> onFailure) {
        Objects.requireNonNull(channel, "channel").sendMessage(getAsCreateData()).queue(message -> {
            registerSentMessage(message);
            if (onSuccess != null) {
                onSuccess.accept(message);
            }
        }, onFailure == null ? ExceptionHandler::handle : onFailure);
    }

    /** Open a DM and send this message there. */
    public void sendTo(User user) {
        Objects.requireNonNull(user, "user").openPrivateChannel().queue(channel -> sendTo(channel),
                exception -> log.error("Could not open a private channel for dynamic message {}", id, exception));
    }

    /** Reply to an interaction
     * <p>
     *     Replies to an interaction using default behavior (ephemeral: false)
     * </p>
     * @param interaction
     */
    public void replyTo(IReplyCallback interaction) {
        replyTo(interaction, false);
    }

    /** Reply to an interaction and register the resulting message for reactive/ephemeral behavior. */
    public void replyTo(IReplyCallback interaction, boolean ephemeral) {
        interaction = Objects.requireNonNull(interaction, "interaction");
        if (interaction.isAcknowledged()) {
            replyTo(interaction.getHook());
        } else {
            interaction.reply(getAsCreateData()).setEphemeral(ephemeral).queue(hook -> {
                Message message = hook.getCallbackResponse().getMessage();
                if (message != null) {
                    registerSentMessage(message);
                }
            }, exception -> log.error("Could not reply with dynamic message {}", id, exception));
        }

    }

    /** Send a follow-up through an interaction hook. */
    public void replyTo(InteractionHook hook) {
        Objects.requireNonNull(hook, "hook").sendMessage(getAsCreateData()).queue(this::registerSentMessage,
                exception -> log.error("Could not send dynamic message {} through interaction hook", id, exception));
    }

    /**
     * Call from an interaction callback after sending {@link #getAsCreateData()} when the
     * message was created by an interaction rather than {@link #sendTo(MessageChannel)}.
     */
    public void registerSentMessage(Message message) {
        Objects.requireNonNull(message, "message");
        if (isEphemeral()) {
            if (message.isFromGuild()) {
                MessageManager.getInstance().registerEphemeralMessage(this, message);
            } else {
                message.delete().queueAfter(deleteAfter, java.util.concurrent.TimeUnit.MINUTES);
            }
        }
        if (reactiveMessage != null) {
            try {
                reactiveMessage.remember(message);
            } catch (Exception exception) {
                log.error("Could not remember reactive dynamic message {}", id, exception);
            }
        }
    }

    /**
     * Retrieves all dynamic message classes.
     * @return
     */
    public static List<DynamicMessage> getAll() throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
        log.info("Retrieving all dynamic message classes");
        // todo replace with Util's dynamic search, once the branches were merged
        Reflections reflections = new Reflections("ch.frily.yubot.service");
        Set<Class<? extends DynamicMessage>> classes = reflections.getSubTypesOf(DynamicMessage.class);

        classes = classes.stream().filter(clazz -> {
            return !clazz.isEnum() && !clazz.isInterface() && !Modifier.isAbstract(clazz.getModifiers());
        }).collect(Collectors.toSet());

        log.info("Found {} dynamic message classes", classes.size());
        // remove classes that do not directly implement the given class type (inheritance)
        classes = classes.stream().filter(clazz -> {
            return Arrays.stream(clazz.getInterfaces()).map(Class::getName).anyMatch(iName -> iName.equals(DynamicMessage.class.getName())) ||
                    clazz.getSuperclass().getName().equals(DynamicMessage.class.getName());
        }).collect(Collectors.toSet());

        log.info("Filtered to {} dynamic message classes", classes.size());

        List<DynamicMessage> dynamicMessages = new ArrayList<>(); // instantiable messages (only messages without constructor arguments)
        classes.forEach(clazz -> {
            try {
                dynamicMessages.add(clazz.getDeclaredConstructor().newInstance());
            } catch (Exception e) {
                log.info("Failed to instantiate dynamic message class {}: {} ", clazz.getName());
                e.printStackTrace();
            }
        });
        return dynamicMessages;
    }

    public static DynamicMessage getByName(String className) throws InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        return getAll().stream().filter(dynamicMessage -> dynamicMessage.getClass().getSimpleName().equals(className)).findFirst().orElse(null);
    }
}
