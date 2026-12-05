package ch.frily.yubot.service;

import ch.frily.yubot.DynamicServiceRessourceLoader;
import ch.frily.yubot.event.EventRegistry;
import ch.frily.yubot.interaction.button.Button;
import ch.frily.yubot.interaction.button.ButtonRegistry;
import ch.frily.yubot.interaction.command.SlashCommandRegistry;
import ch.frily.yubot.interaction.contextmenu.ContextMenuRegistry;
import ch.frily.yubot.interaction.modal.ModalRegistry;
import ch.frily.yubot.interaction.select.SelectRegistry;
import ch.frily.yubot.scheduler.SchedulerRegistry;
import ch.frily.yubot.EnvKey;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.interactions.commands.build.CommandData;
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Registers the features and connects them to the bot
 */
@Slf4j
public class ServiceRegistry {

    public static final String BASE_PACKAGE_DIRECTORY = "ch.frily.yubot.service";

    @Getter
    private final List<IService> services = new ArrayList<>();

    private static ServiceRegistry instance;
    public static ServiceRegistry getInstance() {
        if (instance == null) {
            instance = new ServiceRegistry();
        }
        return instance;
    }

    /**
     * Loads the services and registers their components
     * <p>
     *     This method registers the following components of the services:
     *     <ul>
     *         <li>Slashcommands & Slashcommand-Groups</li>
     *         <li>Context Menus, both User & Message</li>
     *         <li>Buttons</li>
     *         <li>Modals</li>
     *         <li>Select Menus of all type</li>
     *         <li>Schedules</li>
     *         <li>Events</li>
     *     </ul>
     *     Each registered component is then handled in their according register.
     * </p>
     */
    public void register() {
        DynamicServiceRessourceLoader.getClasses(BASE_PACKAGE_DIRECTORY, IService.class).forEach(service -> {
            try {
                this.services.add((IService) service.getMethod("getInstance").invoke(null));
                log.info("Registering service: " + service.getName());
                SlashCommandRegistry.getInstance().registerCommands(service.getPackageName());

            } catch (NoSuchMethodException e) {
                throw new RuntimeException("Could not register service '%s', must have an getInstance() Method: %s".formatted(service.getName(), e.getLocalizedMessage()));
            } catch (IllegalAccessException | InvocationTargetException e) {
                throw new RuntimeException("Could not register service'%s' getInstance() method could not be accessed: %s".formatted(service.getName(), e.getLocalizedMessage()));
            }
        });

        ArrayList<CommandData> commands = new ArrayList<>();

        this.services.forEach(feature -> {
            List<SlashCommandData> slashcommands = SlashCommandRegistry.getInstance().registerCommands(feature.getSlashCommands());
            commands.addAll(slashcommands);
            List<SlashCommandData> slashcommandGroups = SlashCommandRegistry.getInstance().registerGroups(feature.getSlashCommandGroups());
            commands.addAll(slashcommandGroups);
            List<CommandData> ctxMenus = ContextMenuRegistry.getInstance().register(feature.getContextMenus());
            commands.addAll(ctxMenus);
            ButtonRegistry.getInstance().register(feature.getButtons());
            ModalRegistry.getInstance().register(feature.getModals());
            SelectRegistry.getInstance().register(feature.getSelects());
            SchedulerRegistry.getInstance().register(feature.getSchedulers());
            EventRegistry.getInstance().register(feature.getEvents());
        });


        Guild guild = EnvKey.GUILD_YUSERVER.getAsGuild();
        guild.updateCommands()
                .addCommands(commands)
                .queue();
    }

    /**
     * Register any ressource that the given services has to the appropriate registry
     * @param service
     */
    private void registerServiceResources(IService service) {
        String servicePackage = service.getClass().getPackageName();
        log.info(servicePackage);

    }

    private void getButtonResources(String servicePackage) {
        Set<Class<? extends Button>> buttonSet = DynamicServiceRessourceLoader.getClasses(BASE_PACKAGE_DIRECTORY + "." + servicePackage + "." + ButtonRegistry.REGISTRY_PACKAGE_LOCATION, Button.class);
        List<Button> buttons = buttonSet.stream().map(btn -> {
            try {
                return (Button) btn.getConstructor().newInstance();
            } catch (NoSuchMethodException | InstantiationException | IllegalAccessException | InvocationTargetException e) {
                throw new RuntimeException(e.getLocalizedMessage());
            }
        }).toList();
        ButtonRegistry.getInstance().register(buttons);
    }

//    private enum Registrator {
//        BUTTON(ButtonRegistry.REGISTRY_PACKAGE_LOCATION, Button.class);
//
//        final String directory;
//        final Class classType;
//
//        Registrator(String directory, Class classType) {
//            this.directory = directory;
//            this.classType = classType;
//        }
//    }
}
