package ch.frily.yubot.service.postoffice;

import lombok.Getter;
import lombok.Setter;
import net.dv8tion.jda.api.utils.messages.MessageCreateBuilder;
import net.dv8tion.jda.api.utils.messages.MessageCreateData;

import java.util.ArrayList;
import java.util.List;

public class PaginatedDynamicMessage<I> extends DynamicMessage {

    public PaginatedDynamicMessage() {
        super();
        this.setPaginated(true);
    }

    @Getter
    @Setter
    private PaginationSection<I> header;

    @Getter
    private List<PaginationPage<I>> pages = new ArrayList<>();

    /**
     * Set pagination sections
     * <p>
     *     [i] automatically activates pagination
     * </p>
     */
    @Setter
    @Getter
    private List<PaginationSection<I>> sections = new ArrayList<>();

    @Getter
    @Setter
    private PaginationSection<I> footer;



    private MessageCreateData build(int page) {
        PaginationPage<I> renderingPage = pages.get(page);

        MessageCreateBuilder messageCreateBuilder = new MessageCreateBuilder();
        // construct message

        return messageCreateBuilder.build();
    }

    // sections durch 40 = maximale anzahl an sections pro page
    private List<PaginationPage<I>> paginate() {
        int itemsPerPage = flattenSections(sections).size() / 40;

        List<PaginationSection<I>> currentSectionsInPage = new ArrayList<>();
        sections.forEach(item -> {
            if (flattenSections(currentSectionsInPage).size() >= itemsPerPage) {
                PaginationPage<I> page = new PaginationPage<>(header, currentSectionsInPage, footer);
                pages.add(page);
                currentSectionsInPage.clear();

                currentSectionsInPage.add(item);
            }
        });

        return pages;
    }

    /**
     * Flatten all {@link PaginationSection}s into a single list of sections.
     * @return a list of all Items
     */
    private List<I> flattenSections(List<PaginationSection<I>> sections) {
        return sections.stream().map(PaginationSection::items).toList().stream().reduce((a, b) -> {
            a.addAll(b);
            return a;
        }).orElse(new ArrayList<>());
    }
}
