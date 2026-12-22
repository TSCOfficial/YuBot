package ch.frily.yubot.service.activemod.message;

import ch.frily.yubot.service.postoffice.DynamicMessage;
import lombok.Setter;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Member;

import java.awt.*;
import java.time.LocalDateTime;

public class ClosureLogMessage extends DynamicMessage {

    private boolean isOpen;
    private Member initiator;

    /**
     *
     * @param isOpen
     * @param initiator the member triggering the log (first opt in for open, last opt out for close)
     */
    public ClosureLogMessage(boolean isOpen, Member initiator) {
        this.isOpen = isOpen;
        this.initiator = initiator;

        EmbedBuilder embedBuilder = new EmbedBuilder();
        embedBuilder.setColor(getColor());
        embedBuilder.setTitle(getTitle());
        embedBuilder.setDescription(getDescription());

        embedBuilder.setTimestamp(LocalDateTime.now());

        addEmbed(embedBuilder.build());
    }

    private String getTitle() {
        if (isOpen) {
            return "🔓 Server eröffnet";
        } else {
            return "🔒 Server geschlossen";
        }
    }

    private String getDescription() {
        if (isOpen) {
            return """
                    %s (%s) ist nun ein\\*e aktive\\*r Moderator\\*in - Der Server wurde eröffnet.
                    """.formatted(initiator.getAsMention(), initiator.getEffectiveName());
        } else {
            return """
                    %s (%s) hat sich als letzte\\* aktive\\*r Moderator\\*in ausgetragen - Der Server wurde geschlossen.
                    """.formatted(initiator.getAsMention(), initiator.getEffectiveName());
        }
    }

    private Color getColor() {
        if (isOpen) {
            return ch.frily.yubot.util.Color.GREEN;
        } else {
            return ch.frily.yubot.util.Color.RED;
        }
    }
}
