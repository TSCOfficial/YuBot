package ch.frily.yubot.service.ticket.message;

import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.service.ticket.Ticket;
import ch.frily.yubot.service.ticket.button.TicketCloseRequestBtn;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.entities.Member;

import java.time.Instant;

public class TicketReopenedMessage extends DynamicMessage {

    public TicketReopenedMessage(Ticket ticket, Member initiator) {

        EmbedBuilder embedBuilder = new EmbedBuilder();
        embedBuilder.setAuthor(initiator.getEffectiveName(), null, initiator.getEffectiveAvatarUrl());
        embedBuilder.setTitle("🔒 Ticket erneut geöffnet");
        embedBuilder.setDescription(String.format("%s hat das Ticket erneut geöffnet.", initiator.getAsMention()));
        embedBuilder.setColor(initiator.getColors().getPrimary());
        embedBuilder.setTimestamp(Instant.now());
        embedBuilder.setFooter(ticket.getName());

        addEmbed(embedBuilder.build());
        addComponent(ActionRow.of(
                new TicketCloseRequestBtn().build()
        ));
    }
}
