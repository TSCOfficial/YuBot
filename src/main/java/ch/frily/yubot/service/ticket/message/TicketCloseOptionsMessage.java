package ch.frily.yubot.service.ticket.message;

import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.service.ticket.Ticket;
import ch.frily.yubot.service.ticket.button.TicketArchiveBtn;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.entities.Member;

import java.awt.*;
import java.time.LocalDateTime;

/**
 * Message used after the Ticket was closed. Displays Ticket Informations
 */
public class TicketCloseOptionsMessage extends DynamicMessage {

    public TicketCloseOptionsMessage(Ticket ticket, Member initiator, boolean forceClosed) {

        EmbedBuilder embedBuilder = new EmbedBuilder();

        if (initiator != null) {
            embedBuilder.setAuthor(initiator.getEffectiveName(), null, initiator.getEffectiveAvatarUrl());
            embedBuilder.setDescription(initiator.getAsMention() + " hat die schliessung erzwungen.\n\n");
        }

        if (forceClosed) {
            embedBuilder.setTitle("🔒 Ticket schliessung erzwungen");
        } else {
            embedBuilder.setTitle("🔒 Ticket geschlossen");
        }

        embedBuilder.appendDescription("Soll das Ticket gelöscht werden?\n-# Ein Transkript wird automatisch generiert und hinterlegt.");

        if (initiator != null) {
            embedBuilder.setColor(initiator.getColors().getPrimary());
        } else if (ticket.getMemberOwner() != null) {
            embedBuilder.setColor(ticket.getMemberOwner().getColors().getPrimary());
        }

        embedBuilder.setFooter(ticket.getName());
        embedBuilder.setTimestamp(LocalDateTime.now());

        addEmbed(embedBuilder.build());
        addComponent(ActionRow.of(
                new TicketArchiveBtn().build()
        ));
    }
}
