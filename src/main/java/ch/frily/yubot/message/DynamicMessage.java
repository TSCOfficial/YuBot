package ch.frily.yubot.message;

import ch.frily.yubot.EnvKey;
import ch.frily.yubot.util.Util;
import lombok.Getter;
import lombok.Setter;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.utils.messages.*;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Message Context superclass<br>
 * <p>
 *     Using this class, you can create dynamic messages that keep their context depending on the defined uses.<br>
 *     The possible uses are dynamic managed updates of the message, or the deletion of the message.
 * </p>
 *
 * @author Aliz Rose Frily
 * @since v2.7.0
 */
public abstract class DynamicMessage {

    @Setter
    @Getter
    private String id;

    @Setter
    private MessageCreateData messageData;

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
    private String privateMsgContext;

    public MessageCreateData asCreateData() {
        return build();
    }

    public MessageEditData asEditData() {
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
        MessageCreateBuilder messageBuilder = MessageCreateBuilder.from(messageData);

        String deleteInNotice = null;
        if (deleteAfter > 0) {
            long formattedTime = Util.toEpochSeconds(LocalDateTime.now().plusMinutes(deleteAfter));
            deleteInNotice = "\n-# Nachricht wird in <t:%s:R> gelöscht.".formatted(formattedTime);
        }

        String dmMessageFooter = String.format("-# <:ServerIconrund:1574129338222125287> %s ∙ Interest-Forum Management | <t:%s:F>", EnvKey.GUILD_YUSERVER.getAsGuild().getName(), Util.toEpochSeconds(LocalDateTime.now())));

        // add context to message v1 (content)
        if (!messageData.getContent().isBlank()) {
            if (Objects.nonNull(deleteInNotice)) {
                messageBuilder.addContent(deleteInNotice);
            }
            if (isPrivate) {
                messageBuilder.addContent("\n" + dmMessageFooter);
            }
        }

        // add context to message v2 (component)
        if (!messageData.getComponents().isEmpty()) {
            messageBuilder.addComponents(messageData.getComponents());
            messageBuilder.useComponentsV2(true);

            if (Objects.nonNull(deleteInNotice)) {
                messageBuilder.addComponents(TextDisplay.of(deleteInNotice));
            }
            if (isPrivate) {
                notificationMessage.addComponents(Separator.createDivider(Separator.Spacing.SMALL));
                notificationMessage.addComponents(TextDisplay.ofFormat("-# <:ServerIconrund:1574129338222125287> %s ∙ Interest-Forum Management | <t:%s:F>", EnvKey.GUILD_YUSERVER.getAsGuild().getName(), Util.toEpochSeconds(LocalDateTime.now())));
            }
        }
        return messageBuilder.build();
    }

    private void appendContent(String content) {

    }
}
