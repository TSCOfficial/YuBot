package ch.frily.yubot.service.postoffice.message;

import ch.frily.yubot.message.DynamicMessage;
import lombok.Setter;
import net.dv8tion.jda.api.components.MessageTopLevelComponent;

import java.util.ArrayList;
import java.util.List;

/**
 * This class handles the messages defined by the /say command
 */
public class SayMessage implements DynamicMessage {

    @Setter
    private String content;

    @Setter
    private int deleteIn = 0;

    @Setter
    private List<MessageTopLevelComponent> components = new ArrayList<>();

    @Override
    public String getId() {
        return "test-msg";
    }

    @Override
    public String content() {
        return content;
    }

    @Override
    public int deleteIn() {
        return deleteIn;
    }

    @Override
    public List<MessageTopLevelComponent> components() {
        return components;
    }
}
