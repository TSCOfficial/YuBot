package ch.frily.yubot.service.postoffice.slashcommand;

import ch.frily.yubot.interaction.command.ISlashCommand;
import ch.frily.yubot.message.MessageManager;
import ch.frily.yubot.service.postoffice.message.SayMessage;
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
        event.reply(msg.build().asCreate()).queue(hook -> {
            try {
                MessageManager.getInstance().registerEphemeralMessage(msg, hook.getCallbackResponse().getMessage());
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });
    }
}
