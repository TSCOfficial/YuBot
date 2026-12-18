package ch.frily.yubot.service.postoffice;

import java.util.List;
import java.util.Objects;

public record PaginationPage(PaginationSection header, List<PaginationSection> sections, PaginationSection footer) {
    public PaginationPage {
        sections = List.copyOf(Objects.requireNonNull(sections, "sections"));
    }
}
