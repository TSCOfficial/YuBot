package ch.frily.yubot.service.postoffice.slashcommand;

import ch.frily.yubot.interaction.command.ISlashCommand;
import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.service.postoffice.PaginatedDynamicMessage;
import ch.frily.yubot.service.postoffice.PaginationSection;
import ch.frily.yubot.service.postoffice.ReactiveMessageData;
import ch.frily.yubot.service.postoffice.message.SayMessage;
import ch.frily.yubot.service.postoffice.message.TestPagination;
import ch.frily.yubot.service.postoffice.repository.ReactiveMessageRepository;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import org.jspecify.annotations.NonNull;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
public class SystestCmd implements ISlashCommand {
    @Override
    public String getName() {
        return "systest";
    }

    @Override
    public String getDescription() {
        return "Systemtesting - Ephemeral execution state";
    }

    @Override
    public List<Permission> getDefaultPermissions() {
        return List.of(Permission.ADMINISTRATOR);
    }

    @Override
    public void execute(@NonNull SlashCommandInteractionEvent event) throws SQLException, ClassNotFoundException {
//        event.reply("no content").queue();

        //new TestPagination().replyTo(event);

        DynamicMessage msg = new DynamicMessage();
        msg.setComponents(List.of(
                Container.of(
                TextDisplay.of("Test"),
                Separator.createDivider(Separator.Spacing.LARGE),
                TextDisplay.ofFormat("Tested at %s", LocalDateTime.now()),
                ActionRow.of(Button.of(ButtonStyle.PRIMARY, "Test", "test"))
                )
        ));
        msg.setFormat(DynamicMessage.Format.V2);
        msg.setDeleteAfter(1);
        msg.replyTo(event);
    }
}
