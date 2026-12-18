package ch.frily.yubot.service.postoffice;

import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.utils.messages.MessageCreateBuilder;
import net.dv8tion.jda.api.utils.messages.MessageCreateData;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DynamicMessageTest {

    @Test
    void copiesExistingJdaTemplateData() {
        MessageCreateData template = new MessageCreateBuilder()
                .setContent("A template message")
                .build();
        DynamicMessage message = new WelcomeMessage(template);

        assertEquals("A template message", message.getAsCreateData().getContent());
        assertFalse(message.getAsCreateData().isUsingComponentsV2());
    }

    @Test
    void appendsAutomaticDeletionNoticeToV1Content() {
        DynamicMessage message = new DynamicMessage();
        message.setContent("Temporary information");
        message.setDeleteAfter(5);

        MessageCreateData data = message.getAsCreateData();

        assertTrue(data.getContent().startsWith("Temporary information\n"));
        assertTrue(data.getContent().contains("Nachricht wird <t:"));
        assertFalse(data.isUsingComponentsV2());
    }

    @Test
    void buildsV2MessagesAndRejectsLegacyContentMixing() {
        DynamicMessage message = new DynamicMessage();
        message.setFormat(DynamicMessage.Format.V2);
        message.setComponents(List.of(Container.of(TextDisplay.of("V2 content"))));

        assertTrue(message.getAsCreateData().isUsingComponentsV2());

        message.setContent("Not valid in V2");
        assertThrows(IllegalStateException.class, message::getAsCreateData);
    }

    private static class WelcomeMessage extends DynamicMessage {
        private WelcomeMessage(MessageCreateData template) {
            setMessageData(template);
        }
    }
}