package ch.frily.yubot.service.ticket.message;

import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.service.ticket.Ticket;
import ch.frily.yubot.service.ticket.button.TicketCloseRequestAcceptBtn;
import ch.frily.yubot.service.ticket.button.TicketCloseRequestRejectBtn;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.entities.Member;

import java.time.Instant;

public class TicketCloseRequestMessage extends DynamicMessage {

    public TicketCloseRequestMessage(Member initiator, Ticket ticket) {

        setContent(ticket.getMemberOwner().getAsMention());
        EmbedBuilder embedBuilder = new EmbedBuilder();

        embedBuilder.setAuthor(initiator.getEffectiveName(), null, initiator.getEffectiveAvatarUrl());
        embedBuilder.setTitle("🔓 Schliessanfrage");
        embedBuilder.setDescription(String.format(
                "%s hat eine Schliessanfrage gestellt.\nMöchtest du, %s, das Ticket schliessen?",
                initiator.getAsMention(), ticket.getMemberOwner().getAsMention()));
        embedBuilder.setColor(initiator.getColors().getPrimary());
        embedBuilder.setFooter(ticket.getName());
        embedBuilder.setTimestamp(Instant.now());

        addEmbed(embedBuilder.build());

        addComponent(ActionRow.of(
                new TicketCloseRequestAcceptBtn().build(),
                new TicketCloseRequestRejectBtn().build()
        ));
    }
}
