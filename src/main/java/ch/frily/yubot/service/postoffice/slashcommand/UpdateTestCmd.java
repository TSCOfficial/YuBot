package ch.frily.yubot.service.postoffice.slashcommand;

import ch.frily.yubot.interaction.command.ISlashCommand;
import ch.frily.yubot.service.postoffice.ReactiveMessageData;
import ch.frily.yubot.service.postoffice.ReactiveMessageList;
import ch.frily.yubot.service.postoffice.message.SayMessage;
import ch.frily.yubot.service.postoffice.repository.ReactiveMessageRepository;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import org.jspecify.annotations.NonNull;

import java.sql.SQLException;
import java.util.List;

import static org.reflections.Reflections.log;

/** DEVNOTE: TESTING CLASS */
public class UpdateTestCmd implements ISlashCommand {
    @Override
    public String getName() {
        return "updatemsg";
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

        log.info("Updating test message");
        ReactiveMessageList.TEST_MESSAGE.update();
    }
}
