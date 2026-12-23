package ch.frily.yubot.service.postoffice.modal;

import ch.frily.yubot.container.MessageContext;
import ch.frily.yubot.container.StaticContainerRegistry;
import ch.frily.yubot.embed.StaticEmbedRegistry;
import ch.frily.yubot.exception.ExceptionHandler;
import ch.frily.yubot.exception.InvalidStateException;
import ch.frily.yubot.interaction.modal.Modal;
import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.service.postoffice.MessageManager;
import ch.frily.yubot.util.Util;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.components.ModalTopLevelComponent;
import net.dv8tion.jda.api.components.label.Label;
import net.dv8tion.jda.api.components.selections.StringSelectMenu;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.components.textinput.TextInput;
import net.dv8tion.jda.api.components.textinput.TextInputStyle;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.events.interaction.ModalInteractionEvent;
import net.dv8tion.jda.api.interactions.modals.ModalMapping;
import net.dv8tion.jda.api.utils.messages.MessageCreateBuilder;
import net.dv8tion.jda.api.utils.messages.MessageCreateData;
import org.jspecify.annotations.NonNull;

import java.lang.reflect.InvocationTargetException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Creates a forum Post
 * @since v2.5.0
 * @author Aliz Rose Frily
 */
@Slf4j
public class SendEditMessageModal extends Modal {

    @Setter
    private Message message;

    @Override
    public String getId() {
        return "msg-edit-modal";
    }

    @Override
    public String getTitle() {
        if (message != null) {
            return "Nachricht bearbeiten";
        }
        return "Nachricht senden";
    }

    @Override
    public List<ModalTopLevelComponent> getComponents() throws SQLException {
        String modalDescription;
        if (Objects.nonNull(message)) {
            modalDescription = """
                Überschreibe die Nachricht
                """;
        } else {
            modalDescription = """
                    Wähle eine Nachricht aus
                    """;
        }

        StringSelectMenu.Builder messageSelect = StringSelectMenu.create("message-select");
        try {
            messageSelect.setRequired(true);
            messageSelect.setMaxValues(1);
            messageSelect.setMinValues(1);
            if (Objects.nonNull(message)) {
                if (message.isUsingComponentsV2()) {
                    DynamicMessage.getAll().stream().filter(DynamicMessage::isUsingComponentsV2).forEach(message -> {
                        messageSelect.addOption(message.getClass().getSimpleName(), message.getClass().getSimpleName());
                    });
                } else {
                    DynamicMessage.getAll().stream().filter(msg -> !msg.isUsingComponentsV2()).forEach(message -> {
                        messageSelect.addOption(message.getClass().getSimpleName(), message.getClass().getSimpleName());
                    });
                }
            } else {
                DynamicMessage.getAll().forEach(message -> {
                    messageSelect.addOption(message.getClass().getSimpleName(), message.getClass().getSimpleName());
                });
            }

        } catch (NoSuchMethodException | InvocationTargetException | InstantiationException | IllegalAccessException e) {
            ExceptionHandler.handle(e);
        }

        TextInput.Builder deleteInInput = TextInput.create("delete-after", TextInputStyle.SHORT);
        deleteInInput.setPlaceholder("0");
        deleteInInput.setMaxLength(4);
        deleteInInput.setRequired(false);

        List<ModalTopLevelComponent> modalChildren = new ArrayList<>();
        modalChildren.add(TextDisplay.of(modalDescription));

        modalChildren.add(Label.of(
                "Nachricht auswählen",
                messageSelect.build()
        ));
        modalChildren.add(Label.of(
                "Löschen nach...",
                "Nachricht nach x Minuten löschen.",
                deleteInInput.build()
        ));

        return modalChildren;
    }

    @Override
    public void execute(@NonNull ModalInteractionEvent event) throws SQLException, NullPointerException {
        event.deferReply(true).queue();
        ModalMapping containerEmbedMapping = event.getValue("message-select");
        ModalMapping deleteAfterMapping = event.getValue("delete-after");
        int deleteAfter;
        if (deleteAfterMapping != null && !deleteAfterMapping.getAsString().isBlank() && !deleteAfterMapping.getAsString().isEmpty()) {
            deleteAfter = Integer.parseInt(deleteAfterMapping.getAsString());
        } else {
            deleteAfter = 0;
        }

        String messageName = !containerEmbedMapping.getAsStringList().isEmpty() ? containerEmbedMapping.getAsStringList().getFirst() : null;

        if (messageName == null) {
            event.getHook().editOriginalFormat("❌ Du musst eine Nachricht auswählen").queue();
            return;
        }

        try {
            DynamicMessage dynamicMessage = DynamicMessage.getByName(messageName);

            if (hasArgument(event.getCustomId(), "msgId")) {
                // edit message
                String messageId = getArgument(event.getCustomId(), "msgId");

                event.getChannel().retrieveMessageById(messageId).queue(
                        originalMessage -> {
                            try {
                                if (deleteAfter > 0) {
                                    dynamicMessage.setDeleteAfter(deleteAfter);
                                }
                                dynamicMessage.editFrom(originalMessage, updatedMessage -> {
                                            event.getHook().editOriginalFormat("✅ %s wurde erfolgreich aktualisiert", updatedMessage.getJumpUrl()).queue();
                                        },
                                        exception -> {
                                            ExceptionHandler.handle(exception, event);
                                        });
                            } catch (Exception exception) {
                                ExceptionHandler.handle(exception, event);
                            }
                        },
                        exception -> {
                            ExceptionHandler.handle(exception, event);
                        });
            } else {
                // send new message
                String deleteAfterInfo;
                if (deleteAfter > 0) {
                    dynamicMessage.setDeleteAfter(deleteAfter);
                    deleteAfterInfo = String.format(" und wird in %s gelöscht.", Util.calcDuration(deleteAfter));
                } else {
                    deleteAfterInfo = "";
                }
                dynamicMessage.sendTo(event.getChannel(),message -> {
                    event.getHook().editOriginal(String.format("✅ %s wurde erfolgreich gesendet%s", message.getJumpUrl(), deleteAfterInfo.isBlank() ? "." : deleteAfterInfo)).queue();
                });
            }

        } catch (InvocationTargetException | NoSuchMethodException | InstantiationException | IllegalAccessException e) {
            ExceptionHandler.handle(e, event);
        }
    }
}
