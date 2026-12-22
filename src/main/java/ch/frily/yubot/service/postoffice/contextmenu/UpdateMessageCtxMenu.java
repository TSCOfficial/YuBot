package ch.frily.yubot.service.postoffice.contextmenu;

import ch.frily.yubot.Client;
import ch.frily.yubot.exception.ExceptionHandler;
import ch.frily.yubot.exception.InvalidStateException;
import ch.frily.yubot.exception.PermissionDeniedException;
import ch.frily.yubot.interaction.contextmenu.IMessageContextMenu;
import ch.frily.yubot.service.postoffice.ReactiveMessageList;
import ch.frily.yubot.service.postoffice.modal.SendEditMessageModal;
import ch.frily.yubot.service.profile.modal.EditWebhookMessageModal;
import ch.frily.yubot.service.profile.repository.ProfileMessageRepository;
import ch.frily.yubot.util.Util;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.events.interaction.command.MessageContextInteractionEvent;
import org.jspecify.annotations.NonNull;

import java.sql.SQLException;

/**
 * Look up whom a profile belongs to
 */
@Slf4j
public class UpdateMessageCtxMenu implements IMessageContextMenu {
    @Override
    public String getName() {
        return "Update Message";
    }

    @Override
    public void execute(@NonNull MessageContextInteractionEvent event) throws SQLException {
        if (event.getMember() == null) {
            throw new InvalidStateException("Dieser User ist nicht gültig");
        }

        if(Util.isAdministrator(event.getMember())) {
            try {
                ReactiveMessageList reactiveMessage = ReactiveMessageList.getByMessageId(event.getTarget().getIdLong());
                reactiveMessage.update();
                event.reply("Message %s updated".formatted(reactiveMessage.name().toLowerCase())).setEphemeral(true).queue();
            } catch (Exception e) {
                ExceptionHandler.handle(e, event);
            }
        }
    }
}
