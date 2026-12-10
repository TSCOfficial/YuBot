package ch.frily.yubot.service.postoffice.message;

import ch.frily.yubot.message.DynamicMessage;
import ch.frily.yubot.service.postoffice.embed.TeamlistEmbed;
import lombok.Setter;
import net.dv8tion.jda.api.components.MessageTopLevelComponent;
import net.dv8tion.jda.api.utils.messages.MessageCreateBuilder;
import net.dv8tion.jda.api.utils.messages.MessageCreateData;

import java.util.ArrayList;
import java.util.List;

/**
 * This class handles the messages defined by the /say command
 */
public class SayMessage extends DynamicMessage {

    @Setter
    private String content = "";

    public SayMessage() {
        setId("test-msg");
        setDeleteAfter(1);
        MessageCreateBuilder messageCreateBuilder = new MessageCreateBuilder();
        messageCreateBuilder.setContent("Hello World!");
        messageCreateBuilder.addContent(content);
        messageCreateBuilder.addEmbeds(new TeamlistEmbed().build());

        setMessageData(messageCreateBuilder.build());
    }
}
