package ch.frily.yubot.service.ticket.button;

import ch.frily.yubot.EnvKey;
import ch.frily.yubot.interaction.button.Button;
import ch.frily.yubot.service.ticket.Ticket;
import ch.frily.yubot.service.ticket.repository.TicketRepository;
import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.entities.emoji.EmojiUnion;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import org.jspecify.annotations.NonNull;

import java.sql.SQLException;
import java.util.List;

public class TicketReopenBtn extends Button {
    @Override
    public String getId() {
        return "ticket-reopen-btn";
    }

    @Override
    public String getLabel() {
        return "Erneut öffnen";
    }

    @Override
    public ButtonStyle getStyle() {
        return ButtonStyle.SECONDARY;
    }

    @Override
    public EmojiUnion getEmoji() {
        return Emoji.fromFormatted("🔓");
    }

    @Override
    public void execute(@NonNull ButtonInteractionEvent event) throws SQLException {
        Ticket ticket = TicketRepository.getTicketByChannelId(event.getChannelIdLong());
        ticket.reopen(event.getMember(), event);
    }

    @Override
    public List<Role> getAllowedRoles() {
        return List.of(EnvKey.ROLE_YUTEAM.getAsRole());
    }
}
