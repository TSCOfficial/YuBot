package ch.frily.yubot.service.ticket.message;

import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.service.ticket.Ticket;
import ch.frily.yubot.service.ticket.TicketType;
import ch.frily.yubot.service.ticket.button.TicketCloseRequestBtn;
import com.fasterxml.jackson.core.util.Separators;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.entities.Role;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TicketOpenMessage extends DynamicMessage {

    public TicketOpenMessage(Ticket ticket) {
        useComponentsV2();

        String roleMentions = " - " + ticket.getType().getResponsibleRoles().stream().map(Role::getAsMention).collect(Collectors.joining(", "));
        if (ticket.getType() == TicketType.MODTICKET) {
            roleMentions = "";
        }

        List<ContainerChildComponent> children = new ArrayList<>();

        children.add(TextDisplay.ofFormat("## %s", ticket.getType().getLabel()));
        children.add(TextDisplay.ofFormat("""
                Willkommen %s!
                %s
                
                -# Deine Ansprechpersonen: %s
                """, ticket.getMemberOwner().getAsMention(), ticket.getType().getEmbedDescription(), roleMentions));
        children.add(TextDisplay.of("""
                -# Mit </ticket access user:1584241703252922479> kann das Team dem Ticket weitere Personen hinzufügen.
                -# Ticketinhalte werden zu Dokumentationszwecken sicher, und nur für die Serverleitung einsichtlich, hinterlegt.
                """));
        children.add(Separator.createDivider(Separator.Spacing.LARGE));
        children.add(ActionRow.of(List.of(
                new TicketCloseRequestBtn().build()
        )));

        addComponent(Container.of(children));
    }
}
