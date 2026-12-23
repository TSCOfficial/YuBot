package ch.frily.yubot.service.forummanager.modal;

import ch.frily.yubot.EnvKey;
import ch.frily.yubot.container.MessageContext;
import ch.frily.yubot.container.StaticContainerRegistry;
import ch.frily.yubot.interaction.modal.Modal;
import ch.frily.yubot.service.forummanager.entity.CreateCustomPostStorage;
import ch.frily.yubot.service.storage.SessionStorageService;
import lombok.Setter;
import net.dv8tion.jda.api.components.ModalTopLevelComponent;
import net.dv8tion.jda.api.components.attachmentupload.AttachmentUpload;
import net.dv8tion.jda.api.components.label.Label;
import net.dv8tion.jda.api.components.selections.StringSelectMenu;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.components.textinput.TextInput;
import net.dv8tion.jda.api.components.textinput.TextInputStyle;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.channel.concrete.ForumChannel;
import net.dv8tion.jda.api.entities.channel.concrete.ThreadChannel;
import net.dv8tion.jda.api.events.interaction.ModalInteractionEvent;
import net.dv8tion.jda.api.interactions.modals.ModalMapping;
import net.dv8tion.jda.api.utils.FileUpload;
import net.dv8tion.jda.api.utils.messages.MessageCreateBuilder;
import org.jspecify.annotations.NonNull;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Creates a forum Post
 * @since v2.5.0
 * @author Aliz Rose Frily
 */
public class CreateCustomPostModal extends Modal {

    @Setter
    private ForumChannel forumChannel;

    @Setter
    private Member initiator;

    @Override
    public String getId() {
        return "forum-create-modal";
    }

    @Override
    public String getTitle() {
        return "Post erstellen";
    }

    @Override
    public List<ModalTopLevelComponent> getComponents() throws SQLException {
        // check for storage
        CreateCustomPostStorage storage = SessionStorageService.getInstance().getStorage(CreateCustomPostStorage.KEY, initiator, CreateCustomPostStorage.class);

        TextInput.Builder postTitle = TextInput.create("post-title", TextInputStyle.SHORT);
        postTitle.setRequiredRange(2, ThreadChannel.MAX_NAME_LENGTH);
        postTitle.setRequired(true);
        postTitle.setPlaceholder("Titel eingeben...");
        if (storage != null && !storage.title().isBlank()) {
            postTitle.setValue(storage.title());
        }

        TextInput.Builder postMessage = TextInput.create("post-msg", TextInputStyle.PARAGRAPH);
        postMessage.setRequiredRange(10, Message.MAX_CONTENT_LENGTH);
        postMessage.setRequired(false);
        postMessage.setPlaceholder("Nachricht eingeben...");
        if (storage != null && !storage.content().isBlank()) {
            postMessage.setValue(storage.content());
        }

        AttachmentUpload.Builder fileInput = AttachmentUpload.create("attachments");
        fileInput.setMaxValues(Message.MAX_FILE_AMOUNT);
        fileInput.setRequired(false);


        return List.of(
                TextDisplay.of("""
                Wähle aus was du senden möchtest.
                Du kannst eine Textnachricht, mit/ohne Anhängen, und/oder mit/ohne Embeds, senden. Wenn du Container auswählst, kannst du keine Textnachricht oder Einbettung senden.
                """),
                Label.of(
                        "Post Titel",
                        postTitle.build()
                ),
                Label.of(
                        "Textnachricht",
                        "Du must ein Text angeben, ausser du wählst Container an",
                        postMessage.build()
                ),
                Label.of(
                        "Anhänge / Dateien",
                        fileInput.build()
                )
        );
    }

    @Override
    public void execute(@NonNull ModalInteractionEvent event) throws SQLException, NullPointerException {
        String forumId = getArgument(event.getCustomId(), "forumId");

        ModalMapping titleMapping = event.getValue("post-title");
        ModalMapping messageMapping = event.getValue("post-msg");
        ModalMapping attachmentsMapping = event.getValue("attachments");

        String title = titleMapping.getAsString();
        String message = messageMapping.getAsString();
        List<Message.Attachment> attachments = attachmentsMapping.getAsAttachmentList();

        ForumChannel forumChannel = EnvKey.GUILD_YUSERVER.getAsGuild().getForumChannelById(forumId);

        event.deferReply(true).queue();


        // Build the message
        List<String> clashingMessageComponents = new ArrayList<>(); // some components can't be used in the same message
        MessageCreateBuilder messageBuilder = new MessageCreateBuilder();
        AtomicBoolean hasContent = new AtomicBoolean(false);

        if (!message.trim().isBlank()) {
            messageBuilder.addContent(message.trim());
            hasContent.set(true);
        }
        if (!attachments.isEmpty()) {
            List<FileUpload> files = attachments.stream().map(attachment -> {
                return attachment.getProxy().downloadAsFileUpload(attachment.getFileName());
            }).toList();
            messageBuilder.addFiles(files);
            hasContent.set(true);
        }
        if (!hasContent.get()) {
            clashingMessageComponents.add("Bitte gib ein Container, Embed oder eine Nachricht an. Leere Nachrichten können nicht gesendet werden.");
        }

        if (!clashingMessageComponents.isEmpty()) {
            // save data to storage
            CreateCustomPostStorage storage = new CreateCustomPostStorage(forumChannel, title, message);
            SessionStorageService.getInstance().addStorage(CreateCustomPostStorage.KEY, event.getMember(), storage, 10);

            event.getHook().editOriginal(String.join("\n", clashingMessageComponents)).queue();
        } else {
            forumChannel.createForumPost(title, messageBuilder.build()).queue(post -> {
                event.getHook().editOriginalFormat("✅ Der Post %s wurde erfolgreich erstellt.", post.getThreadChannel().getAsMention()).queue();
            });
        }
    }
}
