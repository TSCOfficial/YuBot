package ch.frily.yubot.message;

import ch.frily.yubot.util.Util;
import net.dv8tion.jda.api.components.MessageTopLevelComponent;
import net.dv8tion.jda.api.components.MessageTopLevelComponentUnion;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.utils.messages.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Message interface to build messages more easily
 *
 * @author Aliz Rose Frily
 * @since v2.7.0
 */
public interface IMessage {

    /**
     * This record encapsulates the message create and message edit difference into a common class
     * <p>
     *     This allows the use of {@link #asCreate()} & {@link #asEdit()} directly on the {@link IMessage#build() IMessage.build()} method.
     * </p>
     * @param asCreate
     */
    record BuiltMessageData(MessageCreateData asCreate){
        public MessageEditData asEdit() {
            return MessageEditData.fromCreateData(asCreate);
        }
    }

    String getId();

    /**
     * The content of the message
     * <p>
     *     This only works for Messages without components
     * </p>
     * @return
     */
    default String content() {
        return "";
    };

    default List<MessageTopLevelComponent> components() {
        return List.of();
    }

    /**
     * Delete message in x minutes
     * <p>
     *     When this is set, the message automatically adds a delete notice and adds the message to the deletion system
     * </p>
     * @return the amount of minutes till the message will be deleted
     */
    default int deleteIn() {
        return 0;
    }

    /**
     * Builds the custom message
     * <p>
     *     Use {@link BuiltMessageData#asCreate()} or {@link BuiltMessageData#asEdit()} to be able to use the message after building
     * </p>
     * @return
     */
    default BuiltMessageData build() {
        MessageCreateBuilder messageBuilder = new MessageCreateBuilder();

        String deleteInNotice = null;
        if (deleteIn() > 0) {
            long formattedTime = Util.toEpochSeconds(LocalDateTime.now().plusMinutes(deleteIn()));
            deleteInNotice = "\n-# Nachricht wird in <t:%s:R> gelöscht.".formatted(formattedTime);
        }

        if (!content().isBlank()) {
            messageBuilder.addContent(content());

            if (Objects.nonNull(deleteInNotice)) {
                messageBuilder.addContent(deleteInNotice);
            }
        }
        if (!components().isEmpty()) {
            messageBuilder.addComponents(components());
            messageBuilder.useComponentsV2(true);

            if (Objects.nonNull(deleteInNotice)) {
                messageBuilder.addComponents(TextDisplay.of(deleteInNotice));
            }
        }
        return new BuiltMessageData(messageBuilder.build());
    }
}
