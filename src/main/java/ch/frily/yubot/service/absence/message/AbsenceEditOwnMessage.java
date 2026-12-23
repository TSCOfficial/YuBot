package ch.frily.yubot.service.absence.message;

import ch.frily.yubot.service.postoffice.MessageContext;
import ch.frily.yubot.exception.ExceptionHandler;
import ch.frily.yubot.service.absence.button.AbsenceAddBtn;
import ch.frily.yubot.service.absence.button.AbsenceEditBtn;
import ch.frily.yubot.service.absence.entity.Absence;
import ch.frily.yubot.service.absence.repository.AbsenceRepository;
import ch.frily.yubot.service.postoffice.PaginatedDynamicMessage;
import ch.frily.yubot.service.postoffice.PaginationSection;
import ch.frily.yubot.util.Util;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.section.Section;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.entities.Member;

import java.util.List;

public class AbsenceEditOwnMessage extends PaginatedDynamicMessage {

    public AbsenceEditOwnMessage(MessageContext context) {
        super("edit-own-absence");
        useComponentsV2();

        try {
            PaginationSection header = PaginationSection.of(
                    TextDisplay.of("# Deine Absenzen")
            );
            setHeader(header);

            // Derived from the interaction, so it is restored on every navigation click by itself
            Member member = context.member();

            if (member == null) {
                addSection(PaginationSection.of(
                        TextDisplay.of("⚠️ Member is not defined")
                ));
                return;
            }

            List<Absence> absences = AbsenceRepository.getAbsences(member);
            absences.forEach(this::addSectionText);

            if (absences.isEmpty()) {
                PaginationSection noAbsences = PaginationSection.of(
                        TextDisplay.of("Du hast keine kommenden Absenzen."),
                        Separator.createDivider(Separator.Spacing.LARGE)
                );
                addSection(noAbsences);
            }

            PaginationSection footer = PaginationSection.of(
                    ActionRow.of(new AbsenceAddBtn().build())
            );
            setFooter(footer);

        } catch (Exception e) {
            ExceptionHandler.handle(e);
        }
    }

    private void addSectionText(Absence absence) {
        PaginationSection section = new PaginationSection();
        AbsenceEditBtn btn = new AbsenceEditBtn();
        btn.addArgument("absence_id", absence.getId().toString());

        section.addItems(Section.of(
                btn.build(),
                TextDisplay.ofFormat("## <t:%d:D> - <t:%d:D>", Util.toEpochSeconds(absence.getStartDatetime()), Util.toEpochSeconds(absence.getEndDatetime())),
                TextDisplay.ofFormat("""
                                -# %s %s
                                "%s"
                                Abwesenheitsmeldung: %s
                                -# Erstellt am: <t:%d:F>
                                %s
                                """,
                        absence.getType().getEmoji().getFormatted(), absence.getType().getLabel(),
                        absence.getReason(),
                        absence.isSendNotice() ? "🟢 Aktiv" : "🔴 Deaktiviert",
                        Util.toEpochSeconds(absence.getCreatedAt()),
                        absence.getUpdatedAt() == null ? "" : String.format("-# Zuletzt aktualisiert am: <t:%d:F>", Util.toEpochSeconds(absence.getUpdatedAt()))
                )));
        section.addItems(Separator.createDivider(Separator.Spacing.LARGE));
        addSection(section);
    }
}
