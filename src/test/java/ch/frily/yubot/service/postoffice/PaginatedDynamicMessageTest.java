package ch.frily.yubot.service.postoffice;

import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.components.utils.ComponentIterator;
import net.dv8tion.jda.api.entities.Message;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaginatedDynamicMessageTest {

    @Test
    void splitsItemsAndRepeatsHeaderAndFooterWithinDiscordComponentLimit() {
        PaginatedDynamicMessage message = new PaginatedDynamicMessage();
        message.setHeaderComponents(List.of(TextDisplay.of("Header")));
        message.setFooterComponents(List.of(TextDisplay.of("Footer")));
        message.addComponents(items(50));

        List<PaginationPage> pages = message.getPages();

        assertTrue(pages.size() > 1);
        assertEquals(50, pages.stream()
                .flatMap(page -> page.sections().stream())
                .flatMap(section -> section.items().stream())
                .count());
        assertTrue(pages.stream().allMatch(page -> page.header() != null && page.footer() != null));

        var firstPage = message.getAsCreateData(0);
        assertTrue(firstPage.isUsingComponentsV2());
        assertTrue(ComponentIterator.createStream(firstPage.getComponents()).count()
                <= Message.MAX_COMPONENT_COUNT_IN_COMPONENT_TREE);
    }

    @Test
    void clampsRequestedPageAndRejectsAnOversizedUnsplitComponent() {
        PaginatedDynamicMessage message = new PaginatedDynamicMessage();
        message.addComponents(items(50));

        assertNotNull(message.getAsCreateData(Integer.MAX_VALUE));

        List<ContainerChildComponent> tooLarge = new ArrayList<>(items(40));
        PaginatedDynamicMessage invalid = new PaginatedDynamicMessage();
        invalid.addSection(PaginationSection.of(tooLarge));
        assertThrows(IllegalArgumentException.class, invalid::getPages);
    }

    private static List<ContainerChildComponent> items(int count) {
        return IntStream.range(0, count)
                .mapToObj(index -> (ContainerChildComponent) TextDisplay.of("Item " + index))
                .toList();
    }
}