package ch.frily.yubot.service.ticket.message;

import ch.frily.yubot.EnvKey;
import ch.frily.yubot.service.activemod.repository.ActiveModRepository;
import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.service.postoffice.ReactiveMessageList;
import ch.frily.yubot.service.ticket.TicketService;
import ch.frily.yubot.service.ticket.TicketType;
import ch.frily.yubot.service.ticket.TicketTypeGroup;
import ch.frily.yubot.service.ticket.repository.TicketTypeControlRepository;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;
import net.dv8tion.jda.api.components.section.Section;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.entities.channel.Channel;
import net.dv8tion.jda.api.entities.channel.concrete.ForumChannel;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

@Slf4j
public class TicketPanelMessage extends DynamicMessage {

    public TicketPanelMessage() {
        super();
        useComponentsV2();
        setAllowedMentions();
        setReactiveMessage(ReactiveMessageList.TICKET_PANEL);

        boolean isServerOpen = ActiveModRepository.hasActiveModerators();
        AtomicBoolean hasAnyClosedTypes = new AtomicBoolean(false);

        List<ContainerChildComponent> children = new ArrayList<>();
        children.add(TextDisplay.of("## Ticketsystem"));
        children.add(TextDisplay.of("Wähle die passende Kategorie aus, drücke den dazugehörigen Button und wähle anschliessend die gewünschte Ticketart aus."));
        children.add(TextDisplay.ofFormat(
                        "-# Falls du ein Vorschlag oder anderweitiges Feedback geben willst, kannst du dies gerne in %s schreiben.",
                        EnvKey.CHANNEL_FEEDBACK.getAsChannel(ForumChannel.class, EnvKey.GUILD_YUSERVER).getAsMention()
                )
        );

        if (!isServerOpen) {
            Channel serverClosedChannel = EnvKey.CHANNEL_SERVERGESCHLOSSEN.getAsChannel(TextChannel.class, EnvKey.GUILD_YUSERVER);
            Channel startHereChannel = EnvKey.CHANNEL_STARTHERE.getAsChannel(TextChannel.class, EnvKey.GUILD_YUSERVER);
            children.add(TextDisplay.ofFormat("""
                    ### ⚠️ Server geschlossen
                    **Hinweis:** Der Server ist momentan geschlossen, du siehst also keine Communitychannels mehr. Das Ticketsystem ist aber weiterhin verfügbar.
                    -# Für weitere Informationen, besuche %s und %s.
                    """, serverClosedChannel.getAsMention(), startHereChannel.getAsMention()));
        }

        Arrays.stream(TicketTypeGroup.values()).forEach(typeGroup -> {

            String groupCategories = Arrays.stream(TicketType.values())
                    .filter(type -> type.getGroup() != null && type.getGroup() == typeGroup)
                    .map(type -> {
                        try {
                            boolean typeIsLocked = TicketTypeControlRepository.isTypeLocked(type);
                            String lockIcon = typeIsLocked ? "<:lock:1521623305017102346>" : "";
                            if (typeIsLocked) {
                                hasAnyClosedTypes.set(true);
                            }
                            return String.format("""
                                    - %s %s
                                      -# %s""", type.getLabel(), lockIcon, type.getDescription());
                        } catch (Exception _) {
                            return String.format("- %s", type.getLabel());
                        }
                    }).collect(Collectors.joining("\n"));

            children.add(Separator.createDivider(Separator.Spacing.LARGE));

            children.add(Section.of(
                    TicketService.getInstance().getButtonByTypeGroup(typeGroup).build(),
                    TextDisplay.of(String.format("### %s", typeGroup.getLabel())),
                    TextDisplay.of(typeGroup.getDescription())
            ));
            children.add(TextDisplay.of("**Verfügbare Tickets:**"));
            children.add(TextDisplay.of(groupCategories));

        });

        if (hasAnyClosedTypes.get()) {
            children.add(Separator.createDivider(Separator.Spacing.LARGE));
            children.add(TextDisplay.of("-# *<:lock:1521623305017102346>: Ticketart ist momentan gesperrt und kann nicht geöffnet werden.*"));
        }

        setComponents(List.of(Container.of(children)));
    }
}
