package ch.frily.yubot.service.postoffice;

import ch.frily.yubot.EnvKey;
import ch.frily.yubot.util.Randomizer;
import ch.frily.yubot.util.Util;
import lombok.Getter;
import lombok.Setter;
import net.dv8tion.jda.api.components.MessageTopLevelComponent;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.utils.FileUpload;
import net.dv8tion.jda.api.utils.messages.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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
public class DynamicMessage {

    @Setter
    @Getter
    private String id = Randomizer.alphaNumeric(24);

    @Setter
    @Getter
    private String content;

    @Setter
    @Getter
    private List<MessageEmbed> embeds = new ArrayList<>();

    @Getter
    @Setter
    private List<MessageTopLevelComponent> components = new ArrayList<>();

    @Setter
    @Getter
    private List<FileUpload> files = new ArrayList<>();

    @Setter
    @Getter
    private List<Message.MentionType> allowedMentions = new ArrayList<>();

    /** Delete after <code>x</code> minutes */
    @Getter
    @Setter
    private int deleteAfter = 0;

    /** If the message is for direct messag */
    @Getter
    @Setter
    private boolean isPrivate = false;

    /** Displays the context of the given message, when the message is sent via DM ({@link #setPrivate setPrivate(true)})*/
    @Getter
    @Setter
    private String privateMessageContext;

    @Getter
    @Setter
    private List<PaginationPage> pages = new ArrayList<>();

    public boolean isPaginated() {
        return pages != null && !pages.isEmpty();
    }

    public boolean isEphemeral() {
        return deleteAfter > 0;
    }

    public MessageCreateData getAsCreateData() {
        return build();
    }

    public MessageEditData getAsEditData() {
        return MessageEditData.fromCreateData(build());
    }

    /**
     * Builds the message, appending any message style depending on the set options
     * <p>
     *     Use
     * </p>
     * @return
     */
    private MessageCreateData build() {

        // Building message
        MessageCreateBuilder messageBuilder = new MessageCreateBuilder();
        messageBuilder.setContent(content);
        messageBuilder.setEmbeds(embeds);
        messageBuilder.setFiles(files);
        messageBuilder.setAllowedMentions(allowedMentions);
        if (!components.isEmpty()) {
            messageBuilder.setComponents(components);
            messageBuilder.useComponentsV2(true);

            if (Objects.nonNull(deleteInNotice)) {
                messageBuilder.addComponents(TextDisplay.of(deleteInNotice));
            }
            if (isPrivate) {
                messageBuilder.addComponents(Separator.createDivider(Separator.Spacing.SMALL));
                messageBuilder.addComponents(TextDisplay.of(dmMessageFooter));
            }
        }

        // add private msg context to message v1 (content)
        if (!content.isBlank()) {
            if (isPrivate) {
                messageBuilder.addContent("\n" + dmMessageFooter);
            }
        }

        // add private msg context to message v2 (component)
        if (!components.isEmpty()) {
            messageBuilder.addComponents(components);
            messageBuilder.useComponentsV2(true);


        }
        return messageBuilder.build();
    }

    /**
     * Get the notice telling the user that this message will sonn be deleted.
     * @return
     */
    private String getEphemeralNotice() {
        if (isEphemeral()) {
            long formattedTime = Util.toEpochSeconds(LocalDateTime.now().plusMinutes(deleteAfter));
            return "\n-# Nachricht wird <t:%s:R> gelöscht.".formatted(formattedTime);
        } else {
            return "";
        }
    }

    private String getPrivateMessageFooter() {
        if (isPrivate) {
            return String.format("-# <:ServerIconrund:1574129338222125287> %s ∙ %s | <t:%s:F>", EnvKey.GUILD_YUSERVER.getAsGuild().getName(), getPrivateMessageContext(), Util.toEpochSeconds(LocalDateTime.now()));
        } else {
            return "";
        }
    }

    /**
     * Builds the message that is compatible with the components v2 format
     * @return
     */
    private MessageCreateBuilder buildComponentsV2() {
        MessageCreateBuilder messageBuilder = new MessageCreateBuilder();
        messageBuilder.setFiles(files);
        messageBuilder.setAllowedMentions(allowedMentions);

        if (!components.isEmpty()) {
            messageBuilder.setComponents(components);
            messageBuilder.useComponentsV2(true);

            if (isEphemeral()) {
                messageBuilder.addComponents(TextDisplay.of(getEphemeralNotice()));
            }
            if (isPrivate) {
                messageBuilder.addComponents(Separator.createDivider(Separator.Spacing.SMALL));
                messageBuilder.addComponents(TextDisplay.of(getPrivateMessageFooter()));
            }
        }
    }

    /**
     * Builds the message that is compatible with the message v1 format
     * @return
     */
    private MessageCreateBuilder buildMessageV1()
}
