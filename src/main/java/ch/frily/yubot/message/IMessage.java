package ch.frily.yubot.message;

import net.dv8tion.jda.api.utils.messages.MessageCreateBuilder;
import net.dv8tion.jda.api.utils.messages.MessageData;

/**
 * Message interface to build messages more easily
 *
 * @author Aliz Rose Frily
 * @since v2.7.0
 */
public interface IMessage {

    String getId();

    /**
     *
     * @return
     */
    MessageCreateBuilder messageBuilder();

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
}
