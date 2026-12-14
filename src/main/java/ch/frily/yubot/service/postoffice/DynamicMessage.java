package ch.frily.yubot.service.postoffice;

import ch.frily.yubot.EnvKey;
import ch.frily.yubot.util.Randomizer;
import ch.frily.yubot.util.Util;
import lombok.Getter;
import lombok.Setter;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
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

    /**
     * The data of the message
     */
    @Setter
    private MessageCreateData messageData;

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
    public boolean isPaginated = false;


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
        MessageCreateBuilder messageBuilder = MessageCreateBuilder.from(messageData);

        String deleteInNotice = null;
        if (deleteAfter > 0) {
            long formattedTime = Util.toEpochSeconds(LocalDateTime.now().plusMinutes(deleteAfter));
            deleteInNotice = "\n-# Nachricht wird <t:%s:R> gelöscht.".formatted(formattedTime);
        }

        String dmMessageFooter = String.format("-# <:ServerIconrund:1574129338222125287> %s ∙ Interest-Forum Management | <t:%s:F>", EnvKey.GUILD_YUSERVER.getAsGuild().getName(), Util.toEpochSeconds(LocalDateTime.now()));

        // add private msg context to message v1 (content)
        if (!messageData.getContent().isBlank()) {
            if (Objects.nonNull(deleteInNotice)) {
                messageBuilder.addContent(deleteInNotice);
            }
            if (isPrivate) {
                messageBuilder.addContent("\n" + dmMessageFooter);
            }
        }

        // add private msg context to message v2 (component)
        if (!messageData.getComponents().isEmpty()) {
            messageBuilder.addComponents(messageData.getComponents());
            messageBuilder.useComponentsV2(true);

            if (Objects.nonNull(deleteInNotice)) {
                messageBuilder.addComponents(TextDisplay.of(deleteInNotice));
            }
            if (isPrivate) {
                messageBuilder.addComponents(Separator.createDivider(Separator.Spacing.SMALL));
                messageBuilder.addComponents(TextDisplay.of(dmMessageFooter));
            }
        }
        return messageBuilder.build();
    }
}
