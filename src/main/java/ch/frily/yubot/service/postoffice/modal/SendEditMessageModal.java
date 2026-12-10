package ch.frily.yubot.service.postoffice.modal;

import ch.frily.yubot.container.ContainerContext;
import ch.frily.yubot.container.StaticContainerRegistry;
import ch.frily.yubot.embed.StaticEmbedRegistry;
import ch.frily.yubot.exception.ExceptionHandler;
import ch.frily.yubot.exception.InvalidStateException;
import ch.frily.yubot.interaction.modal.Modal;
import ch.frily.yubot.message.DynamicMessage;
import ch.frily.yubot.message.MessageManager;
import ch.frily.yubot.service.postoffice.message.SayMessage;
import ch.frily.yubot.util.Util;
import lombok.Setter;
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
import net.dv8tion.jda.api.utils.messages.MessageEditBuilder;
import net.dv8tion.jda.api.utils.messages.MessageEditData;
import org.jspecify.annotations.NonNull;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Creates a forum Post
 * @since v2.5.0
 * @author Aliz Rose Frily
 */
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
            modalDescription = message.isUsingComponentsV2() ? """
                Überschreibe die Nachricht mit einem Container.
                -# Die Nachricht verwendet das ComponentsV2-Format, du kannst also ein container auswählen, aber kein Text definieren.
                """ : """
                Überschreibe die Nachricht mit einer TextNachricht und/oder einer Einbettung.
                -# Die Nachricht verwendet das standard MessageV1-Format, du kannst also die Nachricht und Einbettung bearbeiten/überschreiben.
                """;
        } else {
            modalDescription = """
                    Formuliere eine Nachricht.
                    Du kannst entweder Text mit/ohne Einbettungen senden, oder Container.
                    """;
        }

        TextInput.Builder messageContent = TextInput.create("message", TextInputStyle.PARAGRAPH);
        messageContent.setRequiredRange(10, Message.MAX_CONTENT_LENGTH);
        messageContent.setRequired(false);
        messageContent.setPlaceholder("Nachricht eingeben...");
        if (Objects.nonNull(message) && !message.getContentRaw().isBlank()) {
            messageContent.setValue(message.getContentRaw());
        }

        String containerEmbedLabel;
        if (Objects.nonNull(message)) {
            containerEmbedLabel = message.isUsingComponentsV2() ? "Container" : "Embed";
        } else {
            containerEmbedLabel = "Container / Embed";
        }
        StringSelectMenu.Builder containerEmbedSelect = StringSelectMenu.create("container-embed-select");
        containerEmbedSelect.setRequired(false);
        if (Objects.isNull(message) || message.isUsingComponentsV2()) {
            StaticContainerRegistry.sendable().forEach(container -> {
                String option = buildOptionName(container);
                containerEmbedSelect.addOption(option, option);
            });
        }
        if (Objects.isNull(message) || !message.isUsingComponentsV2()) {
            Arrays.stream(StaticEmbedRegistry.values()).forEach(embed -> {
                String option = buildOptionName(embed);
                containerEmbedSelect.addOption(option, option);
            });
        }

        TextInput.Builder deleteInInput = TextInput.create("delete-after", TextInputStyle.SHORT);
        deleteInInput.setPlaceholder("0");
        deleteInInput.setMaxLength(4);
        deleteInInput.setRequired(false);

        List<ModalTopLevelComponent> modalChildren = new ArrayList<>();
        modalChildren.add(TextDisplay.of(modalDescription));
        if (Objects.isNull(message) || !message.isUsingComponentsV2()) {
            modalChildren.add(Label.of(
                    "Textnachricht",
                    messageContent.build()
            ));
        }
        modalChildren.add(Label.of(
                containerEmbedLabel,
                containerEmbedSelect.build()
        ));
        modalChildren.add(Label.of(
                "Löschen nach...",
                "Nachricht nach x Minuten löschen.",
                deleteInInput.build()
        ));

        return modalChildren;
    }

    private enum ComponentType {
        CONTAINER,
        EMBED
    }
    /**
     * composes the name for the container-embed select menu
     * <p>
     *     This is composed by "CONTAINER" & the enum constant name of the selected container:<br>
     *     <code>CONTAINER/MY_CONTAINER</code>
     * </p>
     */
    private String buildOptionName(StaticContainerRegistry containerRegistry) {
        return String.format("%s/%s", ComponentType.CONTAINER.name(), containerRegistry.name());
    }

    /**
     * composes the name for the container-embed select menu
     * <p>
     *     This is composed by "EMBED" & the enum constant name of the selected embed:<br>
     *     <code>CONTAINER/MY_CONTAINER</code>
     * </p>
     */
    private String buildOptionName(StaticEmbedRegistry embedRegistry) {
        return String.format("%s/%s", ComponentType.EMBED.name(), embedRegistry.name());
    }

    @Override
    public void execute(@NonNull ModalInteractionEvent event) throws SQLException, NullPointerException {
        event.deferReply(true).queue();
        ModalMapping messageMapping = event.getValue("message");
        ModalMapping containerEmbedMapping = event.getValue("container-embed-select");
        ModalMapping deleteAfterMapping = event.getValue("delete-after");
        int deleteAfter = Integer.parseInt(deleteAfterMapping.getAsString());

        String newMessageString = Objects.nonNull(messageMapping) ? messageMapping.getAsString() : null;
        String containerEmbedName = !containerEmbedMapping.getAsStringList().isEmpty() ? containerEmbedMapping.getAsStringList().getFirst() : null;

        MessageCreateData newMessageData = buildMessage(event, newMessageString, containerEmbedName);
        DynamicMessage dynamicMessage = new DynamicMessage();
        dynamicMessage.setMessageData(newMessageData);
        dynamicMessage.setDeleteAfter(deleteAfter);

        try {
            // edit message
            String messageId = getArgument(event.getCustomId(), "msgId");

            event.getChannel().retrieveMessageById(messageId).queue(
                    originalMessage -> {
                        try {
                            originalMessage.editMessage(dynamicMessage.getAsEditData()).queue(
                                    updatedMessage -> {
                                        event.getHook().editOriginalFormat("✅ %s wurde erfolgreich aktualisiert", updatedMessage.getJumpUrl()).queue();
                                    },
                                    exception -> {
                                        ExceptionHandler.handle(exception, event);
                                    }
                            );
                        } catch (Exception exception) {
                            ExceptionHandler.handle(exception, event);
                        }
                    },
                    exception -> {
                        ExceptionHandler.handle(exception, event);
                    });
        } catch (InvalidStateException _) {
            // send new message
            event.getChannel().sendMessage(dynamicMessage.getAsCreateData()).queue(message -> {
                MessageManager.getInstance().registerEphemeralMessage(dynamicMessage, message);
                String deleteAfterInfo = "";
                if (deleteAfter > 0) {
                    message.delete().queueAfter(deleteAfter, TimeUnit.SECONDS);
                    deleteAfterInfo = String.format(" und wird in %s gelöscht.", Util.calcDurationSeconds(deleteAfter));
                }
                event.getHook().editOriginal(String.format("✅ Die Nachricht wurde erfolgreich gesendet%s", deleteAfterInfo.isBlank() ? "." : deleteAfterInfo)).queue();
            });
        }



    }

    /**
     * Build the new message
     * @param event the interaction event, to set the context of any container/embed
     * @param message the new message content
     * @param containerEmbedKey the new container/embed-key
     * @return the new message as {@link MessageCreateData}
     */
    private MessageCreateData buildMessage(ModalInteractionEvent event, String message, String containerEmbedKey) {

        // sort the selected embeds/containers
        StaticContainerRegistry container = null;
        StaticEmbedRegistry embed = null;

        if (containerEmbedKey != null) {
            String type = containerEmbedKey.split("/")[0];
            String key = containerEmbedKey.split("/")[1];
            if (type.equals(ComponentType.CONTAINER.name())) {
                container = StaticContainerRegistry.valueOf(key);
            } else if (type.equals(ComponentType.EMBED.name())) {
                embed = StaticEmbedRegistry.valueOf(key);
            }
        }


        // Build the message
        List<String> clashingMessageComponents = new ArrayList<>(); // some components can't be used in the same message
        MessageCreateBuilder messageBuilder = new MessageCreateBuilder();
        AtomicBoolean hasContent = new AtomicBoolean(false);
        if (container != null) {
            ContainerContext ctx = ContainerContext.of(event);
            messageBuilder.setComponents(container.getContainer(ctx));
            messageBuilder.useComponentsV2();
            hasContent.set(true);

            if (message != null && !message.trim().isBlank()) {
                clashingMessageComponents.add("Textnachrichten sind nicht mit Containern kompatibel.");
            }
        } else {
            if (embed != null) {
                messageBuilder.setEmbeds(embed.getEmbed());
                hasContent.set(true);
            }
            if (message != null && !message.trim().isBlank()) {
                messageBuilder.setContent(message.trim());
                hasContent.set(true);
            } else {
                messageBuilder.setContent(null);
            }
        }

        if (!hasContent.get()) {
            clashingMessageComponents.add("Bitte gib ein Container, Embed oder eine Nachricht an. Leere Nachrichten können nicht gesendet werden.");
        }

        if (!clashingMessageComponents.isEmpty()) {
            throw new InvalidStateException("Die Nachricht konnte nicht überschriebnen werden.", String.join("\n", clashingMessageComponents));
        } else {
            return messageBuilder.build();
        }
    }
}
