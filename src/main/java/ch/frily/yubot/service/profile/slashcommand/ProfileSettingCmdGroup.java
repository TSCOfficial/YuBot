package ch.frily.yubot.service.profile.slashcommand;

import ch.frily.yubot.service.profile.Setting;
import ch.frily.yubot.interaction.command.ISlashSubcommand;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

/**
 * Command to control the profile settings.
 * <p>
 *     It uses the enum of {@link Setting} to get the options, the possible arguments (as autocomplete) and such.
 * </p>
 * @author Aliz frily
 */
@Slf4j
public class ProfileSettingCmdGroup implements ISlashSubcommand {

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
        List<ISlashSubcommand> subcommands = new ArrayList<>(Arrays.stream(Setting.values()).map(setting -> {
            return new ProfileSettingFactory().setSetting(setting);
        }).toList());
        subcommands.add(new ProfileSettingResetCmd());
        return subcommands;
    }
}
