package ch.frily.yubot.service.absence.button;

import ch.frily.yubot.service.absence.entity.Absence;
import ch.frily.yubot.service.absence.message.AbsenceDetailMessage;
import ch.frily.yubot.service.absence.repository.AbsenceRepository;
import ch.frily.yubot.interaction.button.Button;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.entities.emoji.EmojiUnion;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import org.jspecify.annotations.NonNull;

import java.sql.SQLException;
import java.util.Objects;

/**
 * Allowes the team to view an absance in detail
 */
@Slf4j
public class AbsenceDetailBtn extends Button {

    @Override
    public String getId() {
        return "absence-detail-btn";
    }

    @Override
    public ButtonStyle getStyle() {
        return ButtonStyle.SECONDARY;
    }

    @Override
    public EmojiUnion getEmoji() {
        return Emoji.fromFormatted("<:eye:1532747011730702336>");
    }

    @Override
    public void execute(@NonNull ButtonInteractionEvent event) throws SQLException, NullPointerException {
        Absence absence = AbsenceRepository.getAbsenceById(Integer.parseInt(getArgument(event.getComponentId(), "absence_id")));

        boolean isOwner = Objects.requireNonNull(event.getMember()).getId().equals(absence.getMember().getId());
        AbsenceDetailMessage detailContainer = new AbsenceDetailMessage(absence, isOwner);
        detailContainer.replyTo(event, true);
    }
}
