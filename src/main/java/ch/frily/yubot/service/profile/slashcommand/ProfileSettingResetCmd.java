package ch.frily.yubot.service.profile.slashcommand;

import ch.frily.yubot.exception.InvalidStateException;
import ch.frily.yubot.exception.PermissionDeniedException;
import ch.frily.yubot.interaction.command.ISlashSubcommand;
import ch.frily.yubot.service.profile.Setting;
import ch.frily.yubot.service.profile.Settings;
import ch.frily.yubot.service.profile.repository.SettingRepository;
import ch.frily.yubot.util.Util;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.interaction.command.CommandAutoCompleteInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.Command;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;
import org.jspecify.annotations.NonNull;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class ProfileSettingResetCmd implements ISlashSubcommand {
    @Override
    public String getName() {
        return "reset";
    }

    @Override
    public String getDescription() {
        return "Setze die Einstellung einer ausgewählten Einstellung zurück.";
    }

    @Override
    public List<OptionData> getOptions() {
        return List.of(
                new OptionData(OptionType.STRING, "setting", "Die einstellung, die zurückgesetzt werden soll", true, true)
        );
    }

    @Override
    public void execute(@NonNull SlashCommandInteractionEvent event) throws SQLException, ClassNotFoundException {
        OptionMapping settingOption = event.getOption("setting");
        Setting setting;
        try {
            setting = Setting.valueOf(settingOption.getAsString());
        } catch (IllegalArgumentException e) {
            throw new InvalidStateException("Die Einstellung '%s' existiert nicht.".formatted(settingOption.getAsString()));
        }

        if (!getAvailableSettings(event.getMember()).contains(setting)) {
            throw new PermissionDeniedException("Du bist nicht berechtigt diese Einstellung zu ändern.");
        }

        SettingRepository.upsertSetting(event.getMember(), setting, null);
        event.reply("Die Einstellung **%s** wurde erfolgreich zurückgesetzt.".formatted(setting.getLabel())).setEphemeral(true).queue();
    }

    @Override
    public Map<String, List<Command.Choice>> getAutocomplete(CommandAutoCompleteInteractionEvent event) throws SQLException {
        List<Command.Choice> allSettingChoices = getAvailableSettings(event.getMember()).stream().map(setting -> {
            return new Command.Choice(setting.getLabel(), setting.name());
        }).toList();
        return Map.of("setting", allSettingChoices);
    }

    /**
     * Gets all available settings for that given member
     * <p>
     *     The available settings depend on the members roles
     * </p>
     * @return
     */
    private List<Setting> getAvailableSettings(Member member) {
        return Arrays.stream(Setting.values()).filter(setting -> {
            return Util.isPermitted(member, setting.getAllowedRoles());
        }).toList();
    }
}
