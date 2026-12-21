package ch.frily.yubot.service.postoffice;

import java.util.List;
import java.util.Objects;

/**
 * This makes a page inside a container, holding multiple sections.
 * <p>
 *     The page header and footer are displayed at the top and bottom of the page.
 * </p>
 * @param header
 * @param sections
 * @param footer
 */
public record PaginationPage(PaginationSection header, List<PaginationSection> sections, PaginationSection footer) {
    public PaginationPage {
        sections = List.copyOf(Objects.requireNonNull(sections, "sections"));
    }
}
