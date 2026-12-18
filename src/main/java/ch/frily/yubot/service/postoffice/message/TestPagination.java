package ch.frily.yubot.service.postoffice.message;

import ch.frily.yubot.service.postoffice.PaginatedDynamicMessage;
import ch.frily.yubot.service.postoffice.PaginationSection;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;

import java.time.LocalDateTime;

public class TestPagination extends PaginatedDynamicMessage {
    
    public TestPagination() {
        super();
        this.addSection(PaginationSection.of(
                TextDisplay.of("#1"),
                TextDisplay.of("Current time is:"),
                TextDisplay.of(String.valueOf(LocalDateTime.now())),
                Separator.createDivider(Separator.Spacing.LARGE),
                TextDisplay.of("End of message")
        ));
        this.addSection(PaginationSection.of(
                TextDisplay.of("#2"),
                TextDisplay.of("Current time is:"),
                TextDisplay.of(String.valueOf(LocalDateTime.now())),
                Separator.createDivider(Separator.Spacing.LARGE),
                TextDisplay.of("End of message")
        ));
        this.addSection(PaginationSection.of(
                TextDisplay.of("#3"),
                TextDisplay.of("Current time is:"),
                TextDisplay.of(String.valueOf(LocalDateTime.now())),
                Separator.createDivider(Separator.Spacing.LARGE),
                TextDisplay.of("End of message")
        ));
        this.addSection(PaginationSection.of(
                TextDisplay.of("#4"),
                TextDisplay.of("Current time is:"),
                TextDisplay.of(String.valueOf(LocalDateTime.now())),
                Separator.createDivider(Separator.Spacing.LARGE),
                TextDisplay.of("End of message")
        ));
        this.addSection(PaginationSection.of(
                TextDisplay.of("#5"),
                TextDisplay.of("Current time is:"),
                TextDisplay.of(String.valueOf(LocalDateTime.now())),
                Separator.createDivider(Separator.Spacing.LARGE),
                TextDisplay.of("End of message")
        ));
        this.addSection(PaginationSection.of(
                TextDisplay.of("#6"),
                TextDisplay.of("Current time is:"),
                TextDisplay.of(String.valueOf(LocalDateTime.now())),
                Separator.createDivider(Separator.Spacing.LARGE),
                TextDisplay.of("End of message")
        ));
        this.addSection(PaginationSection.of(
                TextDisplay.of("#7"),
                TextDisplay.of("Current time is:"),
                TextDisplay.of(String.valueOf(LocalDateTime.now())),
                Separator.createDivider(Separator.Spacing.LARGE),
                TextDisplay.of("End of message")
        ));
        this.addSection(PaginationSection.of(
                TextDisplay.of("#8"),
                TextDisplay.of("Current time is:"),
                TextDisplay.of(String.valueOf(LocalDateTime.now())),
                Separator.createDivider(Separator.Spacing.LARGE),
                TextDisplay.of("End of message")
        ));
        this.addSection(PaginationSection.of(
                TextDisplay.of("#9"),
                TextDisplay.of("Current time is:"),
                TextDisplay.of(String.valueOf(LocalDateTime.now())),
                Separator.createDivider(Separator.Spacing.LARGE),
                TextDisplay.of("End of message")
        ));
        this.addSection(PaginationSection.of(
                TextDisplay.of("#10"),
                TextDisplay.of("Current time is:"),
                TextDisplay.of(String.valueOf(LocalDateTime.now())),
                Separator.createDivider(Separator.Spacing.LARGE),
                TextDisplay.of("End of message")
        ));
        this.addSection(PaginationSection.of(
                TextDisplay.of("#11"),
                TextDisplay.of("Current time is:"),
                TextDisplay.of(String.valueOf(LocalDateTime.now())),
                Separator.createDivider(Separator.Spacing.LARGE),
                TextDisplay.of("End of message")
        ));
    }
}
