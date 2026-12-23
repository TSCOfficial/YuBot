package ch.frily.yubot.service.profile.slashcommand;

import ch.frily.yubot.exception.ExceptionHandler;
import ch.frily.yubot.service.profile.message.ProfileViewMessage;
import ch.frily.yubot.service.profile.repository.ProfileRepository;
import ch.frily.yubot.service.profile.Profile;
import ch.frily.yubot.interaction.command.ISlashSubcommand;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.interaction.command.CommandAutoCompleteInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.Command;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;
import org.jspecify.annotations.NonNull;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@Slf4j
public class ProfileShowCmd implements ISlashSubcommand {
    @Override
    public String getName() {
        return "show";
    }

    @Override
    public String getDescription() {
        return "Öffne dein Profil";
    }

    @Override
    public List<OptionData> getOptions() {
        return List.of(
                new OptionData(OptionType.STRING, "profile", "Eins deiner Profile welches du anschauen möchtest", false, true),
                new OptionData(OptionType.USER, "user", "Profil einer anderen Person einsehen")
        );
    }

    @Override
    public Map<String, List<Command.Choice>> getAutocomplete(CommandAutoCompleteInteractionEvent event) throws SQLException {
        List<Profile> existingProfiles = ProfileRepository.getProfilesFromAccount(event.getMember());
        existingProfiles = ProfileRepository.orderByUsage(existingProfiles);
        if (existingProfiles.isEmpty()) {
            return Map.of();
        } else {
            List<Command.Choice> choices = existingProfiles.stream().map(profile -> {
                String proxy = profile.proxy() != null ? " (" + profile.proxy() + ")" : "";
                String isInUse = profile.isCurrentlyUsed() ? "🟢 " : "";
                return new Command.Choice(isInUse + profile.name() + proxy, profile.profileId());
            }).toList();
            return Map.of("profile", choices);
        }
    }

    @Override
    public void execute(@NonNull SlashCommandInteractionEvent event) throws SQLException {
        event.deferReply(true).queue();
        Member initiator = event.getMember();
        Member target = event.getOption("user") != null ? event.getOption("user").getAsMember() : null;
        ProfileViewMessage profileViewMessage = new ProfileViewMessage(initiator, target);

        ProfileRepository.getCurrentUserProfile(initiator).ifPresent(profileViewMessage::setProfile);
        if (event.getOption("profile") != null) {
            Profile selectedProfile = ProfileRepository.getProfileById(event.getOption("profile").getAsString());
            profileViewMessage.setProfile(selectedProfile);
        }


        profileViewMessage.buildAsync().thenAccept(builtMsg -> {
            builtMsg.replyTo(event.getHook());
        }).exceptionally(e -> ExceptionHandler.fail(e, event));;
    }
}
