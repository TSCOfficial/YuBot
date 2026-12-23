package ch.frily.yubot.service.ticket.message;

import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.service.ticket.Ticket;
import ch.frily.yubot.service.ticket.button.TicketReopenBtn;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.entities.Member;

import java.time.LocalDateTime;

public class TicketCloseAcceptedMessage extends DynamicMessage {

    public TicketCloseAcceptedMessage(Member member, Ticket ticket) {

        EmbedBuilder embedBuilder = new EmbedBuilder();
        embedBuilder.setAuthor(member.getEffectiveName(), null, member.getEffectiveAvatarUrl());
        embedBuilder.setTitle("🔒 Schliessanfrage angenommen");
        embedBuilder.setDescription(member.getAsMention() + " hat die Schliessanfrage angenommen. Das Ticket wird nun geschlossen.");
        embedBuilder.setColor(member.getColors().getPrimary());
        embedBuilder.setFooter(ticket.getName());
        embedBuilder.setTimestamp(LocalDateTime.now());

        addEmbed(embedBuilder.build());

        addComponent(ActionRow.of(
                new TicketReopenBtn().build()
        ));
    }
}
