package ch.frily.yubot.service.postoffice;

import ch.frily.yubot.container.PaginationContainer;
import ch.frily.yubot.exception.InvalidStateException;
import ch.frily.yubot.service.postoffice.button.DynamicPaginationNavBtn;
import ch.frily.yubot.util.Randomizer;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.java.Log;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.components.MessageTopLevelComponent;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.components.utils.ComponentIterator;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.entities.emoji.EmojiUnion;
import net.dv8tion.jda.api.utils.messages.MessageCreateData;
import net.dv8tion.jda.api.utils.messages.MessageEditData;
import org.jetbrains.annotations.Nullable;
import org.reflections.Reflections;

import java.awt.Color;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/** A dynamic message whose container children are automatically split into pages. */
@Slf4j
public abstract class PaginatedDynamicMessage extends DynamicMessage {

    public PaginatedDynamicMessage(String id) {
        setId(id);
    }

    @Getter
    @Setter
    private PaginationSection header;

    @Getter
    @Setter
    private PaginationSection footer;

    private List<PaginationSection> sections = new ArrayList<>();

    private List<PaginationPage> pages = new ArrayList<>();

    @Getter
    @Setter
    private Color accentColor;

    public void setHeaderComponents(Collection<? extends ContainerChildComponent> components) {
        this.header = new PaginationSection(List.of(), new ArrayList<>(components));
    }


    public void setFooterComponents(Collection<? extends ContainerChildComponent> components) {
        this.footer = new PaginationSection(List.of(), new ArrayList<>(components));
    }

    public List<PaginationSection> getSections() {
        return List.copyOf(sections);
    }

    public void setSections(List<PaginationSection> sections) {
        this.sections = new ArrayList<>(Objects.requireNonNull(sections, "sections"));
        this.pages = new ArrayList<>();
    }

    public List<PaginationPage> getPages() {
        buildPages();
        return List.copyOf(pages);
    }

    public void addComponent(ContainerChildComponent component) {
        appendItems(List.of(Objects.requireNonNull(component, "component")));
    }

    public void addComponents(Collection<? extends ContainerChildComponent> components) {
        appendItems(components);
    }

    @SafeVarargs
    public final void addComponents(ContainerChildComponent... components) {
        addComponents(List.of(components));
    }

    public void addSection(PaginationSection section) {
        sections.add(Objects.requireNonNull(section, "section"));
        pages = new ArrayList<>();
    }

    private void appendItems(Collection<? extends ContainerChildComponent> components) {
        List<ContainerChildComponent> appendedItems = new ArrayList<>(Objects.requireNonNull(components, "components"));
        if (appendedItems.isEmpty()) {
            return;
        }
        if (sections.isEmpty()) {
            sections.add(PaginationSection.of(appendedItems));
        } else {
            int lastIndex = sections.size() - 1;
            List<ContainerChildComponent> combinedItems = new ArrayList<>(sections.get(lastIndex).items());
            combinedItems.addAll(appendedItems);
            sections.set(lastIndex, PaginationSection.of(combinedItems));
        }
        pages = new ArrayList<>();
    }

    @Override
    public boolean isPaginated() {
        return true;
    }

    @Override
    public MessageCreateData getAsCreateData() {
        return getAsCreateData(0);
    }

    public MessageCreateData getAsCreateData(int pageIndex) {
        buildPages();
        int boundedPage = Math.clamp(pageIndex, 0, pages.size() - 1);
        PaginationPage page = pages.get(boundedPage);
        List<ContainerChildComponent> children = new ArrayList<>();
        if (header != null) {
            children.addAll(header.items());
        }
        page.sections().forEach(section -> children.addAll(section.items()));
        if (footer != null) {
            children.addAll(footer.items());
        }
        if (children.isEmpty()) {
            children.add(TextDisplay.of("-# Inhalt konnte nicht geladen werde."));
        }
        if (pages.size() > 1) {
            children.addAll(getNavigationComponents(boundedPage, pages.size()));
        }

        net.dv8tion.jda.api.components.container.Container pageContainer =
                net.dv8tion.jda.api.components.container.Container.of(children);
        if (accentColor != null) {
            pageContainer = pageContainer.withAccentColor(accentColor);
        }

        List<MessageTopLevelComponent> messageComponents = new ArrayList<>(getComponents());
        messageComponents.add(pageContainer);
        useComponentsV2();
        return buildCreateData(messageComponents);
    }

    public MessageEditData getAsEditData(int pageIndex) {
        return MessageEditData.fromCreateData(getAsCreateData(pageIndex));
    }

    @Override
    public MessageEditData getAsEditData() {
        return getAsEditData(0);
    }

    /**
     * Retrieves the paginated dynamic message class with the given name.
     * @param name the class name of the pagination message to search for
     * @return
     */
    public static PaginatedDynamicMessage getPaginatedMessage(String name) throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
        // todo replace with Util's dynamic search, once the branches were merged
        Reflections reflections = new Reflections("ch.frily.yubot.service");
        Set<Class<? extends PaginatedDynamicMessage>> classes = reflections.getSubTypesOf(PaginatedDynamicMessage.class);

        classes = classes.stream().filter(clazz -> {
            return !clazz.isEnum() && !clazz.isInterface() && !Modifier.isAbstract(clazz.getModifiers());
        }).collect(Collectors.toSet());

        // remove classes that do not directly implement the given class type (inheritance)
        classes = classes.stream().filter(clazz -> {
            return Arrays.stream(clazz.getInterfaces()).map(Class::getName).anyMatch(iName -> iName.equals(PaginatedDynamicMessage.class.getName())) ||
                    clazz.getSuperclass().getName().equals(PaginatedDynamicMessage.class.getName());
        }).collect(Collectors.toSet());

        Set<Class<? extends PaginatedDynamicMessage>> paginationMessages = classes.stream().filter(paginationMsg -> {
            return paginationMsg.getName().equals(name);
        }).collect(Collectors.toSet());
        return paginationMessages.stream().findFirst().orElseThrow(IllegalStateException::new).getDeclaredConstructor().newInstance();
    }

    private void buildPages() {
        List<PaginationPage> builtPages = paginate(false);
        if (builtPages.size() > 1) {
            builtPages = paginate(true);
        }
        pages = builtPages;
    }

    private List<PaginationPage> paginate(boolean reserveNavigation) {
        int reserved = 1 + getV2FooterComponentCount() + componentCount(getComponents())
                + componentCount(header == null ? List.of() : header.items())
                + componentCount(footer == null ? List.of() : footer.items());
        if (reserveNavigation) {
            reserved += componentCount(getNavigationComponents(0, 2));
        }
        int budget = Message.MAX_COMPONENT_COUNT_IN_COMPONENT_TREE - reserved;
        if (budget < 1) {
            throw new IllegalStateException("Pagination decorations leave no components available for page content");
        }

        List<PaginationPage> result = new ArrayList<>();
        List<PaginationSection> pageSections = new ArrayList<>();
        for (PaginationSection section : sections) {
            List<ContainerChildComponent> sectionItems = new ArrayList<>();
            int pageComponentCount = componentCount(pageSections.stream()
                    .flatMap(existing -> existing.items().stream()).toList());
            for (ContainerChildComponent component : section.items()) {
                boolean addHeader = component == section.items().getFirst() || sectionItems.isEmpty(); // add header if first of section or if new section is empty

                int componentCost = componentCount(List.of(component));
                if (componentCost > budget) {
                    throw new IllegalArgumentException("A single pagination component exceeds Discord's component limit");
                }
                if (pageComponentCount + componentCount(sectionItems) + componentCost > budget) {
                    if (!sectionItems.isEmpty()) {
                        pageSections.add(PaginationSection.of(sectionItems));
                        sectionItems = new ArrayList<>();
                    }
                    if (!pageSections.isEmpty()) {
                        result.add(new PaginationPage(header, pageSections, footer));
                        pageSections = new ArrayList<>();
                    }
                    pageComponentCount = 0;
                }
                if (component == section.items().getFirst() || sectionItems.isEmpty()) {
                    sectionItems.addAll(section.header());
                }
                sectionItems.add(component);
            }
            if (!sectionItems.isEmpty()) {
                pageSections.add(PaginationSection.of(sectionItems));
            }
        }
        if (!pageSections.isEmpty() || result.isEmpty()) {
            result.add(new PaginationPage(header, pageSections, footer));
        }
        return result;
    }

    private List<ContainerChildComponent> getNavigationComponents(int currentPage, int pageCount) {
        List<ContainerChildComponent> navigation = new ArrayList<>();
        navigation.add(Separator.createDivider(Separator.Spacing.LARGE));
        DynamicPaginationNavBtn home = navButton(0, ButtonStyle.PRIMARY,null, Emoji.fromFormatted("<:home:1526737131282763816>"), currentPage == 0);
        DynamicPaginationNavBtn previous = navButton(currentPage - 1, ButtonStyle.SECONDARY, "‹", null, currentPage == 0);
        DynamicPaginationNavBtn indicator = navButton(currentPage, ButtonStyle.SECONDARY, String.valueOf(currentPage + 1), null, true);
        DynamicPaginationNavBtn next = navButton(currentPage + 1, ButtonStyle.SECONDARY, "›", null, currentPage >= pageCount - 1);
        navigation.add(ActionRow.of(home.build(), previous.build(), indicator.build(), next.build()));

        if (!pages.isEmpty()) {
            int currentPageComponentCount = pages.get(currentPage).sections().size();
            int componentCountUptoThisPage = pages.stream().limit(currentPage).mapToInt(page -> page.sections().size()).sum();
            int totalComponents = pages.stream().mapToInt(page -> page.sections().size()).reduce(0, Integer::sum);

            navigation.add(TextDisplay.ofFormat("-# Resultat %d-%d von %d ∙ Seite %d / %d", componentCountUptoThisPage + 1, componentCountUptoThisPage + currentPageComponentCount, totalComponents, currentPage + 1, pageCount));
        } else {
            navigation.add(TextDisplay.ofFormat("-# Keine Ergebnisse gefunden"));
        }

        return navigation;
    }

    private DynamicPaginationNavBtn navButton(int targetPage, ButtonStyle style, @Nullable String label, @Nullable EmojiUnion emoji, boolean disabled) {
        DynamicPaginationNavBtn button = new DynamicPaginationNavBtn();
        button.addArgument("name", this.getClass().getName());
        button.addArgument("p", Math.max(0, targetPage));
        if (Objects.nonNull(emoji)) {
            button.setEmoji(emoji);
        }
        if (Objects.nonNull(label)) {
        button.setLabel(label);
        }
        button.setStyle(style);
        button.setDisabled(disabled);
        return button;
    }

    private static int componentCount(Collection<? extends net.dv8tion.jda.api.components.Component> components) {
        return (int) ComponentIterator.createStream(components).count();
    }
}
