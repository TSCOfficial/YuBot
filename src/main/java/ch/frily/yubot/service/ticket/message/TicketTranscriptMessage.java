package ch.frily.yubot.service.ticket.message;

import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.service.ticket.Ticket;
import ch.frily.yubot.service.ticket.TicketType;
import ch.frily.yubot.util.Util;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;
import net.dv8tion.jda.api.components.filedisplay.FileDisplay;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.utils.FileUpload;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

public class TicketTranscriptMessage extends DynamicMessage {

    public TicketTranscriptMessage(Member initiator, Ticket ticket, FileUpload transcript) {
        useComponentsV2();
        setAllowedMentions();

        List<ContainerChildComponent> children = new ArrayList<>();

        children.add(TextDisplay.ofFormat("### Ticket %s wurde geschlossen", ticket.getName()));
        children.add(Separator.createInvisible(Separator.Spacing.SMALL));

        if (ticket.getType().getGroup() == null) {
            children.add(TextDisplay.ofFormat("**Kategorie**: `%s`", ticket.getType().getLabel()));
        } else {
            children.add(TextDisplay.ofFormat("**Kategorie**: `%s / %s`", ticket.getType().getGroup().getLabel(), ticket.getType().getLabel()));
        }

        String labelOwner = "Erstellt von";
        if (ticket.getType() == TicketType.MODTICKET) {
            labelOwner = "Erstellt für";
        }
        if (ticket.getMemberOwner() != null) {
            children.add(TextDisplay.ofFormat("**%s**: %s (%s)", labelOwner, ticket.getMemberOwner().getAsMention(), ticket.getMemberOwner().getUser().getName()));
        } else {
            children.add(TextDisplay.ofFormat("**%s**: %s *Person hat den Server verlassen*", labelOwner, ticket.getOwnerId()));
        }

        String assignedMember = "**Verantwortlich**: -";

        if (ticket.getAssignee() != null) {
            assignedMember = String.format("**Verantwortlich**: %s (@%s)", ticket.getAssignee().getAsMention(), ticket.getAssignee().getUser().getName());
        }

        children.add(TextDisplay.of(assignedMember));
        children.add(TextDisplay.ofFormat("**Gelöscht von**: %s (@%s)", initiator.getAsMention(), initiator.getUser().getName()));

        long epochTimeCreated = ticket.getChannel().getTimeCreated().toEpochSecond();
        String opendTimeSinceCreation = Util.calcDuration(ticket.getChannel().getTimeCreated(), OffsetDateTime.now());
        children.add(TextDisplay.ofFormat("**Geöffnet am**: <t:%d:F> (%s)", epochTimeCreated, opendTimeSinceCreation));

        if (ticket.getSummary() != null) {
            children.add(TextDisplay.ofFormat("**Zusammenfassung**\n> %s", ticket.getSummary()));
        }
        children.add(Separator.createDivider(Separator.Spacing.LARGE));
        children.add(FileDisplay.fromFile(transcript));
        addFile(transcript);

        addComponent(Container.of(children));
    }
}
