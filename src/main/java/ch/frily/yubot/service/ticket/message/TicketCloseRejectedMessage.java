package ch.frily.yubot.service.ticket.message;

import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.service.ticket.Ticket;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Member;

import java.time.Instant;

public class TicketCloseRejectedMessage extends DynamicMessage {

    public TicketCloseRejectedMessage(Member member, Ticket ticket) {

        EmbedBuilder embedBuilder = new EmbedBuilder();

        embedBuilder.setAuthor(member.getEffectiveName(), null, member.getEffectiveAvatarUrl());
        embedBuilder.setTitle("❌ Schliessanfrage abgelehnt");
        embedBuilder.setDescription(member.getAsMention() + "hat die Schliessanfrage abgelehnt.");
        embedBuilder.setColor(member.getColors().getPrimary());
        embedBuilder.setFooter(ticket.getName());
        embedBuilder.setTimestamp(Instant.now());

        addEmbed(embedBuilder.build());
    }
}
