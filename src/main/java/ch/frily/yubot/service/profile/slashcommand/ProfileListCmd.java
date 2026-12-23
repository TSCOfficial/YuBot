package ch.frily.yubot.service.profile.slashcommand;

import ch.frily.yubot.service.profile.message.ProfileListMessage;
import ch.frily.yubot.service.profile.repository.ProfileRepository;
import ch.frily.yubot.service.profile.Profile;
import ch.frily.yubot.interaction.command.ISlashSubcommand;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import org.jspecify.annotations.NonNull;

import java.sql.SQLException;
import java.util.List;

@Slf4j
public class ProfileListCmd implements ISlashSubcommand {
    @Override
    public String getName() {
        return "list";
    }

    @Override
    public String getDescription() {
        return "Liste all deine Profile auf";
    }

    @Override
    public void execute(@NonNull SlashCommandInteractionEvent event) throws SQLException {
        event.deferReply(true).queue();
        List<Profile> existingProfiles = ProfileRepository.getProfilesFromAccount(event.getMember());
        existingProfiles = ProfileRepository.orderByUsage(existingProfiles);
        ProfileListMessage listMessage = new ProfileListMessage(existingProfiles);

        listMessage.replyTo(event.getHook());
    }
}
