package ch.frily.yubot.service.postoffice.slashcommand;

import ch.frily.yubot.interaction.command.ISlashCommand;
import ch.frily.yubot.service.postoffice.ReactiveMessageData;
import ch.frily.yubot.service.postoffice.message.SayMessage;
import ch.frily.yubot.service.postoffice.repository.ReactiveMessageRepository;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import org.jspecify.annotations.NonNull;

import java.sql.SQLException;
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

        SayMessage msg = new SayMessage();
        event.reply(msg.getAsCreateData()).queue(hook -> {
            log.info("defining reactive message...");
            //MessageManager.getInstance().registerEphemeralMessage(msg, hook.getCallbackResponse().getMessage());
            ReactiveMessageData msgData = new ReactiveMessageData("TEST_MESSAGE", hook.getCallbackResponse().getMessage());
            try {
                log.info("upserting reactive message");
                ReactiveMessageRepository.upsertDynamicMessage(msgData);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });
    }
}
