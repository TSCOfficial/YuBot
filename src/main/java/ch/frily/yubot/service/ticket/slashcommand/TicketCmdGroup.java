package ch.frily.yubot.service.ticket.slashcommand;

import ch.frily.yubot.interaction.command.ISlashCommandGroup;
import ch.frily.yubot.interaction.command.ISlashSubcommand;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class TicketCmdGroup implements ISlashCommandGroup {
    @Override
    public String getName() {
        return "ticket";
    }

    @Override
    public String getDescription() {
        return "Steuere das Ticketsystem.";
    }

    @Override
    public List<ISlashSubcommand> getSubcommands() {
        return List.of(
                new TicketCloseCmd(),
                new TicketAccessSubCmdGroup(),
                new TicketTypeControlCmd(),
                new TicketOpenmodCmd(),
                new TicketReopenCmd(),
                new TicketSearchSubCmdGroup()
        );
    }
}
