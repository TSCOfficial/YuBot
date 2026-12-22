package ch.frily.yubot.service.postoffice;

import lombok.Getter;
import net.dv8tion.jda.api.components.Component;
import net.dv8tion.jda.api.components.MessageTopLevelComponent;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * This makes a section inside a page, holding multiple items.
 * <p>
 *     The section header is displayed at the top of the section. If the section is split up into multiple pages, the header is displayed at the top of the section on each page, to assure readability.
 * </p>
 */
public class PaginationSection {

    @Getter
    private List<ContainerChildComponent> header = new ArrayList<>();

    @Getter
    private List<ContainerChildComponent> items = new ArrayList<>();

    public static PaginationSection of(ContainerChildComponent... items) {
        return new PaginationSection().addItems(items);
    }

    public static PaginationSection of(List<ContainerChildComponent> items) {
        return new PaginationSection().addItems(items);
    }

    public PaginationSection setHeader(List<ContainerChildComponent> header) {
        this.header = header;
        return this;
    }

    public PaginationSection addItems(List<ContainerChildComponent> components) {
        items.addAll(components);
        return this;
    }

    public PaginationSection addItems(ContainerChildComponent... components) {
        items.addAll(List.of(components));
        return this;
    }
}
