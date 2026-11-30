package ch.frily.yubot.service.profile.slashcommand;

import ch.frily.yubot.Client;
import ch.frily.yubot.exception.ExceptionHandler;
import ch.frily.yubot.service.profile.Setting;
import ch.frily.yubot.service.profile.SettingChoice;
import ch.frily.yubot.interaction.command.ISlashSubcommand;
import ch.frily.yubot.util.Util;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.entities.channel.concrete.PrivateChannel;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.exceptions.ErrorResponseException;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.requests.ErrorResponse;
import org.jspecify.annotations.NonNull;

import java.util.*;

/**
 * Command to control the profile settings.
 * <p>
 *     It uses the enum of {@link Setting} to get the options, the possible arguments (as autocomplete) and such.
 * </p>
 * @author Aliz frily
 */
@Slf4j
public class ProfileSettingCmd implements ISlashSubcommand {

    @Override
    public String getName() {
        return "setting";
    }

    @Override
    public String getDescription() {
        return "Ändere deine Profileinstellungen";
    }

    @Override
    public List<ISlashSubcommand> getSubcommands() {
        return Arrays.stream(Setting.values()).map(setting -> {
            return new ProfileSettingFactory().setSetting(setting);
        }).toList();
    }
}
