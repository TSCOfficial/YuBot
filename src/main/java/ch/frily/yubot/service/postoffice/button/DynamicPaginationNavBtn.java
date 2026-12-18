package ch.frily.yubot.service.postoffice.button;

import ch.frily.yubot.interaction.button.Button;
import ch.frily.yubot.service.postoffice.PaginatedDynamicMessage;
import lombok.Setter;
import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import net.dv8tion.jda.api.entities.emoji.EmojiUnion;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.utils.messages.MessageCreateData;
import net.dv8tion.jda.api.utils.messages.MessageEditData;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.InvocationTargetException;

public class DynamicPaginationNavBtn extends Button {

    @Setter
    private ButtonStyle style = ButtonStyle.SECONDARY;

    @Nullable
    @Setter
    private EmojiUnion emoji;

    @Nullable
    @Setter
    private String label;

    @Setter
    private boolean disabled;

    @Override
    public String getId() {
        return "dynamic-page-nav";
    }

    @Override
    public ButtonStyle getStyle() {
        return style;
    }

    @Override
    public @Nullable EmojiUnion getEmoji() {
        return emoji;
    }

    @Override
    public @Nullable String getLabel() {
        return label;
    }

    @Override
    public boolean isDisabled() {
        return disabled;
    }

    @Override
    public void execute(@NonNull ButtonInteractionEvent event) {
        String componentId = event.getComponentId();
        String name = getArgument(componentId, "name");
        int page = Integer.parseInt(getArgument(componentId, "p"));
        boolean isOriginalView = !event.getMessage().isEphemeral(); // only the original message is NOT ephemeral. This prevents continuous ephemeral messages
        try {
            if (isOriginalView) {
                MessageCreateData messageData = PaginatedDynamicMessage.getPaginatedMessage(name).getAsCreateData(page);

                event.reply(messageData).setEphemeral(true).queue();
            } else {
                MessageEditData messageData = PaginatedDynamicMessage.getPaginatedMessage(name).getAsEditData(page);

                event.editMessage(messageData).queue();
            }

        } catch (NoSuchMethodException | InvocationTargetException |InstantiationException | IllegalAccessException e) {
            event.reply("Diese Pagination ist nicht mehr verfügbar. Bitte sende die Nachricht erneut.")
                    .setEphemeral(true)
                    .queue();
            throw new RuntimeException(e);
        }

    }
}