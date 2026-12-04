package ch.frily.yubot.service;

import ch.frily.yubot.DynamicServiceRessourceLoader;
import ch.frily.yubot.event.EventRegistry;
import ch.frily.yubot.interaction.command.ISlashCommand;
import ch.frily.yubot.service.absence.AbsenceService;
import ch.frily.yubot.service.activemod.ActivemodService;
import ch.frily.yubot.service.eventtool.EventReminderService;
import ch.frily.yubot.service.forummanager.ForumManagerService;
import ch.frily.yubot.service.game.WordChainGameService;
import ch.frily.yubot.service.postoffice.PostOfficeService;
import ch.frily.yubot.service.profile.ProfileService;
import ch.frily.yubot.service.storage.SessionStorageService;
import ch.frily.yubot.service.ticket.TicketService;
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
    public void load() {
        DynamicServiceRessourceLoader.getClasses("ch.frily.yubot.service", IService.class).forEach(service -> {
            try {
                this.services.add((IService) service.getMethod("getInstance").invoke(null));
                log.info("Registered service: " + service.getName());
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
}
