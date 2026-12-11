package ch.frily.yubot.service.activemod.button;

import ch.frily.yubot.exception.ExceptionHandler;
import ch.frily.yubot.service.activemod.ActiveMod;
import ch.frily.yubot.service.postoffice.DynamicMessageList;
import ch.frily.yubot.service.profile.repository.SettingRepository;
import ch.frily.yubot.interaction.button.Button;
import ch.frily.yubot.service.activemod.modal.SelectActiveModSendTypeModal;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import org.jspecify.annotations.NonNull;

import java.sql.SQLException;
import java.util.Objects;

/**
 * When the last active mod wants to opt-out via command, the bot askes to approve the opt-out before closing the server
 */
@Slf4j
public class ActiveModOptInBtn extends Button {
    @Override
    public String getId() {
        return "activemod-optin";
    }

    @Override
    public String getLabel() {
        return "Opt-in";
    }

    @Override
    public ButtonStyle getStyle() {
        return ButtonStyle.SUCCESS;
    }

    @Override
    public void execute(@NonNull ButtonInteractionEvent event) throws SQLException {
        Member member = Objects.requireNonNull(event.getMember());
        if (Objects.isNull(SettingRepository.getSettings(member))) {
            // If the user does not have set the activeModSendInDm in Profile, request to set it
            event.replyModal(new SelectActiveModSendTypeModal().build()).queue();
            return;
        }

        event.deferReply(true).queue();
        DynamicMessageList.ACTIVE_MOD_DASHBOARD.update();

        ActiveMod.registerModerator(event.getMember()).thenAccept(response -> {
            event.getHook().sendMessage(response).setEphemeral(true).queue();
        }).exceptionally(throwable -> {
            return ExceptionHandler.fail(throwable, event);
        });
    }
}
