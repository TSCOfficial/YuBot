package ch.frily.yubot.service.activemod.button;

import ch.frily.yubot.exception.PermissionDeniedException;
import ch.frily.yubot.service.activemod.ActiveMod;
import ch.frily.yubot.service.activemod.Closure;
import ch.frily.yubot.service.activemod.repository.ActiveModRepository;
import ch.frily.yubot.interaction.button.Button;
import ch.frily.yubot.EnvKey;
import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import org.jetbrains.annotations.NotNull;

import java.sql.SQLException;
import java.util.Objects;

/**
 * Reject the activity request and opt-out
 */
public class ActiveModActivityRejectBtn extends Button {
    @Override
    public String getId() {
        return "activemod-activity-reject-btn";
    }

    @Override
    public String getLabel() {
        return "Opt-out";
    }

    @Override
    public ButtonStyle getStyle() {
        return ButtonStyle.SECONDARY;
    }

    @Override
    public void execute(@NotNull ButtonInteractionEvent event) throws SQLException {
        ActiveMod forActiveMod = Objects.requireNonNull(ActiveModRepository.getModeratorByActivityRequestMessageId(event.getMessageIdLong()));
        Closure.deleteRequestedAttentionMessages();
        if (Objects.equals(event.getMember(), forActiveMod.member())) {
            Guild guild = EnvKey.GUILD_YUSERVER.getAsGuild();
            guild.removeRoleFromMember(forActiveMod.member(), EnvKey.ROLE_ACTIVEMOD.getAsRole()).queue();
            event.getMessage().delete().queue();
            event.reply("✅ Du wurdest erfolgreich als Active-mod entfernt.").setEphemeral(true).queue();
        } else {
            throw new PermissionDeniedException(String.format("Nur %s kann seine/ihre Anfrage ablehnen.", forActiveMod.member().getAsMention()));
        }
    }
}
