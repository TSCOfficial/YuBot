package ch.frily.yubot.service.postoffice.contextmenu;

import ch.frily.yubot.Client;
import ch.frily.yubot.service.postoffice.modal.SendEditMessageModal;
import ch.frily.yubot.service.profile.repository.ProfileMessageRepository;
import ch.frily.yubot.exception.InvalidStateException;
import ch.frily.yubot.exception.PermissionDeniedException;
import ch.frily.yubot.interaction.contextmenu.IMessageContextMenu;
import ch.frily.yubot.service.profile.modal.EditWebhookMessageModal;
import ch.frily.yubot.util.Util;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.events.interaction.command.MessageContextInteractionEvent;
import org.jspecify.annotations.NonNull;

import java.sql.SQLException;

/**
 * Look up whom a profile belongs to
 */
@Slf4j
public class EditMessageCtxMenu implements IMessageContextMenu {
    @Override
    public String getName() {
        return "Edit Message";
    }

    @Override
    public void execute(@NonNull MessageContextInteractionEvent event) throws SQLException {
        if (event.getMember() == null) {
            throw new InvalidStateException("Dieser User ist nicht gültig");
        }

        if (event.getTarget().getAuthor().getId().equals(Client.getInstance().getClient().getSelfUser().getId())) {
            if (Util.isAdministrator(event.getMember())) {
                // Handle bot messages
                SendEditMessageModal modal = new SendEditMessageModal();
                modal.setMessage(event.getTarget());
                modal.addArgument("msgId", event.getTarget().getId());
                event.replyModal(modal.build()).queue();
            } else {
                throw new PermissionDeniedException("Nur Administratoren können Bot-Nachrichten bearbeiten");
            }
        } else {
            // handle profile webhook messages
            boolean isOwner = ProfileMessageRepository.isOwner(event.getMember(), event.getTarget());

            if (!event.getTarget().isWebhookMessage()) {
                throw new InvalidStateException("Keine Profil-Nachricht", "Es können nur Webhook-\"Profil\"-Nachrichten bearbeitet werden.");
            }

            if (!isOwner) {
                throw new PermissionDeniedException("Nur das Konto, welches diese Nachricht verfasst hat, kann die Nachricht bearbeiten");
            }

            EditWebhookMessageModal modal = new EditWebhookMessageModal();
            modal.setMessage(event.getTarget());
            event.replyModal(modal.build()).queue();
        }

    }
}
