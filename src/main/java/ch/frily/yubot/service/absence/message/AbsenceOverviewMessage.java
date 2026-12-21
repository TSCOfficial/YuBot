package ch.frily.yubot.service.absence.message;

import ch.frily.yubot.EnvKey;
import ch.frily.yubot.exception.ExceptionHandler;
import ch.frily.yubot.service.absence.entity.Absence;
import ch.frily.yubot.service.absence.AbsenceCalendarChart;
import ch.frily.yubot.service.absence.button.AbsenceAddBtn;
import ch.frily.yubot.service.absence.button.AbsenceDetailBtn;
import ch.frily.yubot.service.absence.button.AbsenceEditOwnBtn;
import ch.frily.yubot.service.absence.repository.AbsenceRepository;
import ch.frily.yubot.service.postoffice.PaginatedDynamicMessage;
import ch.frily.yubot.service.postoffice.PaginationSection;
import ch.frily.yubot.service.postoffice.ReactiveMessageList;
import ch.frily.yubot.util.MessageUtil;
import ch.frily.yubot.util.Util;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;
import net.dv8tion.jda.api.components.mediagallery.MediaGallery;
import net.dv8tion.jda.api.components.mediagallery.MediaGalleryItem;
import net.dv8tion.jda.api.components.section.Section;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
public class AbsenceOverviewMessage extends PaginatedDynamicMessage {

    /** Roles that are taken in account for when displaying the roles of an absenced member */
    private static final List<Role> DISPLAYABLE_ROLES = Stream.of(
            EnvKey.ROLE_OWNER,
            EnvKey.ROLE_SERVERLEITUNG,
            EnvKey.ROLE_MODERATOR,
            EnvKey.ROLE_AWARENESS,
            EnvKey.ROLE_DEVELOPER,
            EnvKey.ROLE_DESIGN,
            EnvKey.ROLE_EVENT,
            EnvKey.ROLE_DESIGN,
            EnvKey.ROLE_SOCIALMEDIATEAM,
            EnvKey.ROLE_CONNECTOR,
            EnvKey.ROLE_TWITCHMOD
    ).map(EnvKey::getAsRole).toList();

    /**
     * All absences split up into day-absences, grouped by the day they belong to
     * <p></p>
     * A multi-day absence appears once per day it covers while sharing the same {@link Absence#getId()}.
     */
    @Getter
    private Map<LocalDate, List<Absence>> dayAbsences = new TreeMap<>();

    public AbsenceOverviewMessage() {
        super("absence_overview");
        log.info("Creating absence overview message");
    }

    public AbsenceOverviewMessage build(int amountDaysDisplayed) {
        log.info("Building absence overview message");
        useComponentsV2();
        setReactiveMessage(ReactiveMessageList.ABSENCES);

        try {
            this.dayAbsences = AbsenceRepository.getAbsencesPerDay();

            List<ContainerChildComponent> header = new ArrayList<>();
            header.add(TextDisplay.of("## Abwesenheiten"));
            setHeader(PaginationSection.of(header));

            if (dayAbsences.isEmpty()) {
                addComponent((ContainerChildComponent) TextDisplay.of("Es sind keine Abwesenheiten vorhanden."));
            }

            for (Map.Entry<LocalDate, List<Absence>> entry : dayAbsences.entrySet()) {
                addSection(addDaySection(entry.getKey(), entry.getValue()));
            }

            List<ContainerChildComponent> footer = new ArrayList<>();
            LocalDate firstAbsence = dayAbsences.keySet().stream().findFirst().orElseThrow();
            YearMonth month = YearMonth.of(firstAbsence.getYear(), firstAbsence.getMonth());
            LocalDate displayingTo = null;
            if (amountDaysDisplayed > 0) {
                displayingTo = firstAbsence.plusDays(amountDaysDisplayed - 1);
            }
            try {
                footer.add(MediaGallery.of(MediaGalleryItem.fromFile(AbsenceCalendarChart.generate(month, firstAbsence, displayingTo))));
            } catch (Exception e) {
                footer.add(Separator.createDivider(Separator.Spacing.LARGE));
                ExceptionHandler.handle(e);
            }
            footer.add(TextDisplay.ofFormat("-# Stand %s", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))));
            footer.add(ActionRow.of(
                    new AbsenceAddBtn().build(),
                    new AbsenceEditOwnBtn().build()
            ));
            setFooter(PaginationSection.of(footer));

        } catch (Exception e) {
            ExceptionHandler.handle(e);
        }

        return this;
    }

    /**
     * Display all day-absences of a single day
     * @param day The day the absences belong to
     * @param absences The day-absences of that day
     */
    private PaginationSection addDaySection(LocalDate day, List<Absence> absences) {

        String todayTag = day.equals(LocalDate.now(EnvKey.TIMEZONE.getAsZoneId())) ? "*(Heute)*" : "";

        List<ContainerChildComponent> sectionHeader = new ArrayList<>();
        sectionHeader.add(TextDisplay.ofFormat("""
                        ### %d. %s %d %s
                        """,
                day.getDayOfMonth(), MessageUtil.translateMonth(day.getMonth()), day.getYear(), todayTag));

        List<ContainerChildComponent> daySection = new ArrayList<>();

        absences.forEach(absence -> daySection.add(addAbsenceText(day, absence)));

        return PaginationSection.of(daySection).setHeader(sectionHeader);
    }

    /**
     * Display a single day-absence
     * @param day The day the absence belongs to
     * @param absence The day-absence to display
     */
    private Section addAbsenceText(LocalDate day, Absence absence) {
        String timeRange = "Ganzer Tag";
        if (!isWholeDay(day, absence)) {
            if (absence.getEndDatetime().toLocalTime() == LocalTime.MAX) {
                timeRange = String.format("Ab <t:%d:t> bis Tagesende",
                        Util.toEpochSeconds(absence.getStartDatetime()));
            } else if (absence.getStartDatetime().toLocalTime() == LocalTime.of(0, 0)) {
                timeRange = String.format("Tagesanfang bis <t:%d:t>",
                        Util.toEpochSeconds(absence.getEndDatetime()));
            } else {
                timeRange = String.format("<t:%d:t> - <t:%d:t>",
                        Util.toEpochSeconds(absence.getStartDatetime()), Util.toEpochSeconds(absence.getStartDatetime()));

            }
        }

        AbsenceDetailBtn detailBtn = new AbsenceDetailBtn();
        detailBtn.addArgument("absence_id", absence.getId().toString());

        return Section.of(detailBtn.build(), TextDisplay.ofFormat("""
                > **%s**
                > -# %s
                > %s %s
                """,
                absence.getMember().getEffectiveName(),
                getTeamRoles(absence.getMember()).stream().map(Role::getAsMention).collect(Collectors.joining(", ")),
                absence.getType().getEmoji().getFormatted(), timeRange)
        );
    }

    /**
     * Get the team roles of a member to show what teams the member is part of
     * @param member the member to get the roles from
     * @return a list of the members displayable roles
     */
    private List<Role> getTeamRoles(Member member) {
        return member.getRoles().stream().filter(DISPLAYABLE_ROLES::contains).toList();
    }

    /**
     * Check if a day-absence covers its whole day
     * @param day The day the absence belongs to
     * @param absence The day-absence to check
     * @return True if it starts at the beginning of the day and ends at its end, false if not
     */
    private static boolean isWholeDay(LocalDate day, Absence absence) {
        return !absence.getStartDatetime().isAfter(day.atStartOfDay())
                && !absence.getEndDatetime().isBefore(day.atTime(LocalTime.MAX).withNano(0));
    }
}
