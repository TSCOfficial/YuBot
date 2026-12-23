package ch.frily.yubot.service.postoffice.slashcommand;

import ch.frily.yubot.exception.ExceptionHandler;
import ch.frily.yubot.exception.InvalidStateException;
import ch.frily.yubot.interaction.command.ISlashCommand;
import ch.frily.yubot.service.postoffice.DynamicMessage;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.Command;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;
import org.jspecify.annotations.NonNull;

import java.lang.reflect.InvocationTargetException;
import java.sql.SQLException;
import java.util.List;

public class SendCmd implements ISlashCommand {
    @Override
    public String getName() {
        return "send";
    }

    @Override
    public String getDescription() {
        return "Versende Nachrichten mit diversen inhalten.";
    }

    @Override
    public List<OptionData> getOptions() {
        OptionData message = new OptionData(OptionType.STRING, "message", "Die vorgefertigte Nachricht, die du senden möchtest", true);
        try {
            DynamicMessage.getAll().forEach(dynamicMessage -> {
                message.addChoice(dynamicMessage.getClass().getSimpleName(), dynamicMessage.getClass().getSimpleName());
            });
        } catch (Exception e) {
            ExceptionHandler.handle(e);
            message.addChoice("no messages found", "[no-message-found-error]");
        }
        OptionData editFrom = new OptionData(OptionType.STRING, "edit", "Die Nachricht (ID), die du bearbeiten möchtest", false);
        return List.of(message, editFrom);
    }

    @Override
    public List<Permission> getDefaultPermissions() {
        return List.of(Permission.ADMINISTRATOR);
    }

    @Override
    public void execute(@NonNull SlashCommandInteractionEvent event) throws SQLException, ClassNotFoundException {
        OptionMapping messageMapping = event.getOption("message");
        OptionMapping editFromMapping = event.getOption("edit");

        if (messageMapping == null || messageMapping.getAsString().isEmpty()) {
            throw new InvalidStateException("Es wurde keine Nachricht angegeben.");
        }
        if (messageMapping.getAsString().equalsIgnoreCase("[no-message-found-error]")) {
            throw new InvalidStateException("Nachrichten konnten nicht geladen werden.");
        }
        try {
            DynamicMessage dynamicMessage = DynamicMessage.getByName(messageMapping.getAsString());
            if (dynamicMessage == null) {
                throw new ClassNotFoundException("Die angegebene Nachricht '%s' konnte nicht gefunden werden.".formatted(messageMapping.getAsString()));
            }
            if (editFromMapping != null) {
                event.getChannel().retrieveMessageById(editFromMapping.getAsLong()).queue(dynamicMessage::editFrom);
            } else {
                dynamicMessage.sendTo(event.getChannel());
            }
        } catch (InvocationTargetException | NoSuchMethodException | InstantiationException | IllegalAccessException e) {
            ExceptionHandler.handle(e, event);
        }
    }

}
