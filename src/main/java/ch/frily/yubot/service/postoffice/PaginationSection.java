package ch.frily.yubot.service.postoffice;

import net.dv8tion.jda.api.components.Component;
import net.dv8tion.jda.api.components.MessageTopLevelComponent;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;

import java.util.List;
import java.util.Objects;

/**
 * This makes a section inside a page, holding multiple items.
 * <p>
 *     The section header is displayed at the top of the section. If the section is split up into multiple pages, the header is displayed at the top of the section on each page, to assure readability.
 * </p>
 * @param header
 * @param items
 */
public record PaginationSection(List<ContainerChildComponent> header, List<ContainerChildComponent> items) {
    public PaginationSection {
        items = List.copyOf(Objects.requireNonNull(items, "items"));
    }

    public static PaginationSection of(ContainerChildComponent... items) {
        return new PaginationSection(List.of(), List.of(items));
    }

    public PaginationSection setHeader(List<ContainerChildComponent> header) {
        return new PaginationSection(header, items);
    }

    public PaginationSection addItems(ContainerChildComponent... components) {
        items.addAll(List.of(components));
        return new PaginationSection(header, items);
    }

    public static PaginationSection of(List<ContainerChildComponent> items) {
        return new PaginationSection(List.of(), items);
    }
}
