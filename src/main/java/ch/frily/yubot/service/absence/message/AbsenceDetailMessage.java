package ch.frily.yubot.service.absence.message;

import ch.frily.yubot.service.absence.entity.Absence;
import ch.frily.yubot.service.absence.button.AbsenceEditBtn;
import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.util.MessageUtil;
import ch.frily.yubot.util.Util;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;
import net.dv8tion.jda.api.components.section.Section;
import net.dv8tion.jda.api.components.section.SectionContentComponent;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;

import java.util.ArrayList;
import java.util.List;

public class AbsenceDetailMessage extends DynamicMessage {

    public AbsenceDetailMessage(Absence absence, boolean isOwner) {
        super();
        setAllowedMentions();
        useComponentsV2();
        
        List<ContainerChildComponent> children = new ArrayList<>();

        String fromDate = String.format("%d. %s", absence.getStartDatetime().getDayOfMonth(), MessageUtil.translateMonth(absence.getStartDatetime().getMonth()));
        long fromTimestamp = Util.toEpochSeconds(absence.getStartDatetime());
        String toDate = String.format("%d. %s", absence.getEndDatetime().getDayOfMonth(), MessageUtil.translateMonth(absence.getEndDatetime().getMonth()));
        long toTimestamp = Util.toEpochSeconds(absence.getEndDatetime());
        children.add(TextDisplay.ofFormat("## Abwesenheit %s - %s", fromDate, toDate));
        children.add(TextDisplay.ofFormat("-# %s (%s)", absence.getMember().getAsMention(), absence.getMember().getEffectiveName()));
        children.add(TextDisplay.ofFormat("**Typ:** %s %s", absence.getType().getEmoji().getFormatted(), absence.getType().getLabel()));
        children.add(TextDisplay.ofFormat("**Begründung:** %s", absence.getReason()));
        children.add(TextDisplay.ofFormat("Abwesend vom <t:%d:F> bis <t:%d:F>", fromTimestamp, toTimestamp));


        children.add(Separator.createDivider(Separator.Spacing.LARGE));

        AbsenceEditBtn btn = new AbsenceEditBtn();
        btn.addArgument("absence_id", absence.getId().toString());

        if (isOwner) {
            List<SectionContentComponent> metadata = new ArrayList<>();
            metadata.add(TextDisplay.ofFormat("-# Erstellt am: <t:%d:F>", Util.toEpochSeconds(absence.getCreatedAt())));
            if (absence.getUpdatedAt() != null) {
                metadata.add(TextDisplay.ofFormat("-# Aktualisiert am: <t:%d:F>", Util.toEpochSeconds(absence.getUpdatedAt())));
            }
            children.add(Section.of(
                            btn.build(),
                            metadata
            ));
        } else {
            children.add(TextDisplay.ofFormat("-# Erstellt am: <t:%d:F>", Util.toEpochSeconds(absence.getCreatedAt())));
            if (absence.getUpdatedAt() != null) {
                children.add(TextDisplay.ofFormat("-# Aktualisiert am: <t:%d:F>", Util.toEpochSeconds(absence.getUpdatedAt())));
            }
        }

        addComponent(Container.of(children));
    }
}
