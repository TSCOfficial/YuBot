package ch.frily.yubot.service.activemod;

import ch.frily.yubot.database.IRepository;
import ch.frily.yubot.event.IEvent;
import ch.frily.yubot.interaction.button.Button;
import ch.frily.yubot.interaction.command.ISlashCommand;
import ch.frily.yubot.interaction.command.ISlashCommandGroup;
import ch.frily.yubot.interaction.modal.Modal;
import ch.frily.yubot.interaction.select.ISelect;
import ch.frily.yubot.scheduler.IScheduler;
import ch.frily.yubot.service.DynamicServiceRessourceLoader;
import ch.frily.yubot.service.Service;
import ch.frily.yubot.service.activemod.button.*;
import ch.frily.yubot.service.activemod.event.OnOptInEvent;
import ch.frily.yubot.service.activemod.event.OnOptOutEvent;
import ch.frily.yubot.service.activemod.modal.SelectActiveModSendTypeModal;
import ch.frily.yubot.service.activemod.repository.ActiveModControlRepository;
import ch.frily.yubot.service.activemod.repository.ActiveModRepository;
import ch.frily.yubot.service.activemod.repository.ActiveModTrackingRepository;
import ch.frily.yubot.service.activemod.schedule.ActiveModActivityScheduler;
import ch.frily.yubot.service.activemod.select.ActiveModTrackingDetailSelect;
import ch.frily.yubot.service.activemod.slashcommand.ActiveModCmdGroup;
import ch.frily.yubot.service.activemod.slashcommand.VoiceCheck;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.events.Event;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Slf4j
public class ActivemodService extends Service {

    private static ActivemodService instance;

    public static ActivemodService getInstance() {
        if (instance == null) {
            instance = new ActivemodService();
        }
        return instance;
    }

    @Override
    public String getName() {
        return "Serverschliessung";
    }

    @Override
    public String getDescription() {
        return "Verwaltet die Schliessung des Servers anhand der Active-Mods.";
    }

    @Override
    public List<ISlashCommand> getSlashCommands() {
        List<ISlashCommand> slashCommands = new ArrayList<>(); // todo perfection command instantiation
        try {
            Set<Class<? extends ISlashCommand>> slashcommandClasses = DynamicServiceRessourceLoader.getClasses("ch.frily.yubot.service.ticket.slashcommand", ISlashCommand.class);
            slashcommandClasses.forEach(slashcommandClass -> {
                try {
                    log.info("Dynamic loaded class: " + slashcommandClass.getName());
                    if (!slashcommandClass.isInterface()) {
                        slashCommands.add(slashcommandClass.getDeclaredConstructor().newInstance());
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }

            });
        } catch (Exception e) {
            log.info(e.getMessage());
        }
        return slashCommands;
    }

    @Override
    public List<ISlashCommandGroup> getSlashCommandGroups() {
        return List.of(
                new ActiveModCmdGroup()
        );
    }

    @Override
    public List<Button> getButtons() {
        return List.of(
                new ActiveModActivityProveBtn(),
                new ActiveModActivityRejectBtn(),
                new ActiveModApproveOptOutBtn(),
                new ActiveModCancelOptOutBtn(),
                new ActiveModOptInBtn(),
                new ActiveModOptOutBtn(),
                new ActiveModShowStatisticBtn(),
                new ActiveModStatisticGoToHomeBtn()
        );
    }

    @Override
    public List<Modal> getModals() {
        return List.of(
                new SelectActiveModSendTypeModal()
        );
    }

    @Override
    public List<ISelect> getSelects() {
        return List.of(
                new ActiveModTrackingDetailSelect()
        );
    }

    @Override
    public List<IScheduler> getSchedulers() {
        return List.of(
                ActiveModActivityScheduler.getInstance()
        );
    }

    @Override
    public List<IEvent<? extends Event>> getEvents() {
        return List.of(
                OnOptInEvent.getInstance(),
                OnOptOutEvent.getInstance()
        );
    }

    @Override
    public List<IRepository> getRepositories() {
        return List.of(
                new ActiveModRepository(),
                new ActiveModControlRepository(),
                new ActiveModTrackingRepository()
        );
    }
}
