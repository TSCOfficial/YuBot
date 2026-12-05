package ch.frily.yubot.interaction.command;

import ch.frily.yubot.DynamicServiceRessourceLoader;
import ch.frily.yubot.exception.PermissionDeniedException;
import ch.frily.yubot.interaction.button.Button;
import ch.frily.yubot.interaction.button.ButtonRegistry;
import ch.frily.yubot.service.ServiceRegistry;
import ch.frily.yubot.util.Util;
import javassist.NotFoundException;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.entities.IMentionable;
import net.dv8tion.jda.api.events.interaction.command.CommandAutoCompleteInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.AutoCompleteQuery;
import net.dv8tion.jda.api.interactions.commands.Command;
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData;

import java.lang.reflect.InvocationTargetException;
import java.sql.SQLException;
import java.util.*;

@Slf4j
public class SlashCommandRegistry {

    /**
     * The package name where the slashcommand resources are located.<br>
     * ⚠️ Not using this as a package name will result in the slashcommands not being registered and therefore unavailable to use!
     * @since v2.6.0
     */
    public static final String REGISTRY_PACKAGE_LOCATION = "slashcommand";



    private static SlashCommandRegistry instance;

    // name, SlashCommand
    private final Map<String, ISlashCommand> commands = new HashMap<>();
    // group-subname, SlashCommand (, SlashSubCommand)
    private final Map<String, ISlashSubcommand> subcommands = new HashMap<>();

    public static SlashCommandRegistry getInstance() {
        if (instance == null) {
            instance = new SlashCommandRegistry();
        }
        return instance;
    }

    /**
     * Register slashcommands (one level, without any subcommands) from a given service
     * @param servicePackage the package path where the service is located (e.g.: <code>ch.frily.yubot.service.ticket</code>)
     * @return a list of slashcommands
     * @since v2.6.0
     */
    public List<SlashCommandData> registerCommands(String servicePackage) {
        Set<Class<? extends ISlashCommand>> cmdSet = DynamicServiceRessourceLoader.getClasses(servicePackage + "." + REGISTRY_PACKAGE_LOCATION, ISlashCommand.class);
        List<SlashCommandData> commands = cmdSet.stream().map(cmdClass -> {
            try {
                ISlashCommand cmd = cmdClass.getConstructor().newInstance();
                this.commands.put(cmd.getName(), cmd);
                log.info("Registered slashcommand '{}'", cmd.getName());
                return cmd.build();
            } catch (NoSuchMethodException | InstantiationException | IllegalAccessException |
                     InvocationTargetException e) {
                throw new RuntimeException(e.getLocalizedMessage());
            }
        }).toList();
        return commands;
    }

    /**
     * Register slashcommand-groups (two & three levels), from a given service
     * @param servicePackage he package path where the service is located (e.g.: <code>ch.frily.yubot.service.ticket</code>)
     * @return a list of slashcommands
     * @since v2.6.0
     */
    public List<SlashCommandData> registerGroups(String servicePackage) {
        Set<Class<? extends ISlashCommandGroup>> cmdSet = DynamicServiceRessourceLoader.getClasses(servicePackage + "." + REGISTRY_PACKAGE_LOCATION, ISlashCommandGroup.class);
        List<SlashCommandData> commandGroups = cmdSet.stream().map(cmdGroupClass -> {
            try {
                ISlashCommandGroup cmdGroup = cmdGroupClass.getConstructor().newInstance();

                List<String> registeredCmdNames = cmdGroup.getSubcommands().stream().map(cmd -> {
                    if (cmd.getSubcommands().isEmpty()) {
                        subcommands.put(cmdGroup.getName() + " " + cmd.getName(), cmd);
                        return "'" + cmd.getName() + "'";
                    } else {
                        List<String> registeredSubcmdNames = cmd.getSubcommands().stream().map(subcmd -> {
                            subcommands.put(cmdGroup.getName() + " " + cmd.getName() + " " + subcmd.getName(), subcmd);
                            return "'" + subcmd.getName() + "'";
                        }).toList();
                        return "'" + cmd.getName() + "' [with subcommands " + String.join(", ", registeredSubcmdNames) + "]";
                    }

                }).toList();

                log.info("Registered slashcommand '{}' with subcommands {}", cmdGroup.getName(), String.join(", ", registeredCmdNames));
                return cmdGroup.build();
            } catch (NoSuchMethodException | InstantiationException | IllegalAccessException |
                     InvocationTargetException e) {
                throw new RuntimeException(e.getLocalizedMessage());
            }
        }).toList();
        return commandGroups;
    }

    /**
     * Dispatch the event from an eventlistener to the appropriate interaction executor
     * @param event Slashcommand interaction
     */
    public void dispatchInteractionEvent(SlashCommandInteractionEvent event) throws NotFoundException, SQLException, ClassNotFoundException {
        Map<String, ISlashCommand> allSlashCommands = new HashMap<>();
        allSlashCommands.putAll(commands);
        allSlashCommands.putAll(subcommands);

        ISlashCommand command = allSlashCommands.get(event.getFullCommandName());
        if (command == null) {
            throw new NotFoundException(String.format("Slashcommand '%s' konnte nicht gefunden werden.", event.getFullCommandName()));
        }

        // Check if user is allowed to execute command
        if (!Util.isAdministrator(Objects.requireNonNull(event.getMember())) && !command.getAllowedRoles().isEmpty() && command.getAllowedRoles().stream().noneMatch(role -> event.getMember().getRoles().contains(role))) {
            throw new PermissionDeniedException(String.format("Nur Mitglieder\\*innen mit einer der folgenden Rollen können diesen Befehl ausführen: %s", String.join(", ", command.getAllowedRoles().stream().map(IMentionable::getAsMention).toList())));
        }

        command.execute(event);
    }

    public void dispatchAutocompleteEvent(CommandAutoCompleteInteractionEvent event) throws SQLException {
        Map<String, ISlashCommand> allSlashCommands = new HashMap<>();
        allSlashCommands.putAll(commands);
        allSlashCommands.putAll(subcommands);

        ISlashCommand command = allSlashCommands.get(event.getFullCommandName());
        if (command == null) {
            return;
        }

        AutoCompleteQuery focusedOptionName = event.getFocusedOption();
        List<Command.Choice> choices = command.getAutocomplete(event).getOrDefault(focusedOptionName.getName(), List.of())
                .stream().filter(choice -> choice.getName().toLowerCase().contains(focusedOptionName.getValue().toLowerCase())).toList();

        event.replyChoices(choices.stream().limit(25).toList()).queue();
    }
}
