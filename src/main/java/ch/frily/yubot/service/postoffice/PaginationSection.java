package ch.frily.yubot.service.postoffice;

import net.dv8tion.jda.api.components.Component;
import net.dv8tion.jda.api.components.MessageTopLevelComponent;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;

import java.util.List;
import java.util.Objects;

public record PaginationSection(List<ContainerChildComponent> items) {
    public PaginationSection {
        items = List.copyOf(Objects.requireNonNull(items, "items"));
    }

    public static PaginationSection of(ContainerChildComponent... items) {
        return new PaginationSection(List.of(items));
    }

    public static PaginationSection of(List<ContainerChildComponent> items) {
        return new PaginationSection(items);
    }
}
