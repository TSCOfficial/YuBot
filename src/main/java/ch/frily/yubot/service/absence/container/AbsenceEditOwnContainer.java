package ch.frily.yubot.service.absence.container;

import ch.frily.yubot.container.MessageContext;
import ch.frily.yubot.container.PaginationContainer;
import ch.frily.yubot.container.PaginationItem;
import ch.frily.yubot.container.StaticContainerRegistry;
import ch.frily.yubot.exception.ExceptionHandler;
import ch.frily.yubot.service.absence.entity.Absence;
import ch.frily.yubot.service.absence.repository.AbsenceRepository;
import ch.frily.yubot.service.absence.button.AbsenceAddBtn;
import ch.frily.yubot.service.absence.button.AbsenceEditBtn;
import ch.frily.yubot.util.Util;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.section.Section;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.entities.Member;

import java.util.List;

public class AbsenceEditOwnContainer extends PaginationContainer {

    public AbsenceEditOwnContainer(MessageContext context) {
        super(StaticContainerRegistry.ABSENCE_EDITOWN, context);
        try {
            PaginationItem header = new PaginationItem();
            header.addChild(TextDisplay.of("# Deine Absenzen"));
            setHeader(header);

            // Derived from the interaction, so it is restored on every navigation click by itself
            Member member = context.member();

            if (member == null) {
                addItem(TextDisplay.of("Member not defined"));
                return;
            }

            List<Absence> absences = AbsenceRepository.getAbsences(member);
            absences.forEach(this::addSectionText);

            if (absences.isEmpty()) {
                PaginationItem noAbsences = new PaginationItem();
                noAbsences.addChild(TextDisplay.of("Du hast keine kommenden Absenzen."));
                noAbsences.addChild(Separator.createDivider(Separator.Spacing.LARGE));
                addItem(noAbsences);
            }

            PaginationItem footer = new PaginationItem();
            footer.addChild(ActionRow.of(new AbsenceAddBtn().build()));
            setFooter(footer);

        } catch (Exception e) {
            ExceptionHandler.handle(e);
        }
    }

        private void addSectionText(Absence absence) {
        PaginationItem section = new PaginationItem();
        AbsenceEditBtn btn = new AbsenceEditBtn();
        btn.addArgument("absence_id", absence.getId().toString());

        section.addChild(Section.of(btn.build(),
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
        section.addChild(Separator.createDivider(Separator.Spacing.LARGE));
        addItem(section);
    }
}
