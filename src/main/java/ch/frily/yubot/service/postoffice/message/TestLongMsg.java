package ch.frily.yubot.service.postoffice.message;

import ch.frily.yubot.service.postoffice.LongMessage;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;

public class TestLongMsg extends LongMessage {

    public TestLongMsg() {
        super();

        addComponent(TextDisplay.of("Lorem Ipsum1"));

        split();

        addComponent(TextDisplay.of("Lorem Ipsum2"));
        addComponent(TextDisplay.of("Lorem Ipsum3"));
        addComponent(TextDisplay.of("Lorem Ipsum4"));

        split();

        addComponent(TextDisplay.of("Lorem Ipsum5"));
        addComponent(TextDisplay.of("Lorem Ipsum6"));
        addComponent(TextDisplay.of("Lorem Ipsum7"));
        addComponent(TextDisplay.of("Lorem Ipsum8"));
        addComponent(TextDisplay.of("Lorem Ipsum9"));

        split();

        addComponent(TextDisplay.of("Lorem Ipsum10"));
        addComponent(TextDisplay.of("Lorem Ipsum11"));
    }
}
