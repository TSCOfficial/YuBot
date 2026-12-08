package ch.frily.yubot.service.postoffice.message;

import ch.frily.yubot.message.IMessage;
import ch.frily.yubot.service.postoffice.button.AddServeropenRoleBtn;
import net.dv8tion.jda.api.components.MessageTopLevelComponent;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;

import java.util.List;

public class TestMessage implements IMessage {
    @Override
    public String getId() {
        return "test-msg";
    }

//    @Override
//    public String content() {
//        return "Test hallo test 1 2 3";
//    }

    @Override
    public List<MessageTopLevelComponent> components() {
        return List.of(
                TextDisplay.of("Hallo"),
                Separator.createDivider(Separator.Spacing.LARGE),
                ActionRow.of(
                        new AddServeropenRoleBtn().build()
                )
        );
    }

    @Override
    public int deleteIn() {
        return IMessage.super.deleteIn();
    }
}
