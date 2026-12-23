package ch.frily.yubot.service.profile.button;

import ch.frily.yubot.exception.ExceptionHandler;
import ch.frily.yubot.service.profile.message.ProfileViewMessage;
import ch.frily.yubot.service.profile.repository.ProfileRepository;
import ch.frily.yubot.exception.InvalidStateException;
import ch.frily.yubot.service.profile.Profile;
import ch.frily.yubot.interaction.button.Button;
import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import org.jspecify.annotations.NonNull;

import java.sql.SQLException;

public class UseProfileBtn extends Button {
    private boolean disabled = false;

    public void disable(boolean disabled) {
        this.disabled = disabled;
    }
    public String getId() {
        return "use-profile-btn";
    }

    @Override
    public String getLabel() {
        return "Profil anwenden";
    }

    @Override
    public ButtonStyle getStyle() {
        return ButtonStyle.PRIMARY;
    }

    @Override
    public boolean isDisabled() {
        return disabled;
    }

    @Override
    public void execute(@NonNull ButtonInteractionEvent event) throws SQLException {
        String profileId = null;
        try {
            profileId = getArgument(event.getComponentId(), "p");
        } catch (InvalidStateException e) {
            // ignore missing argument (sets to default profile)
        }

        ProfileViewMessage newProfileViewMessage = new ProfileViewMessage(event.getMember(), event.getMember());
        String reply;
        if (profileId == null) {
            ProfileRepository.unselectProfiles(event.getMember());
            reply = "✅ Profilauswahl zurückgesetzt.\n-# Du verwendest nun kein Profil mehr.";
        } else {
            Profile profile = ProfileRepository.getProfileById(profileId);
            ProfileRepository.selectProfile(profile);
            newProfileViewMessage.setProfile(profile);
            reply = String.format("✅ Profil **%s** wird nun angewendet.\n-# Du sendest absofort deine Nachrichten als %s", profile.name(), profile.name());
        }




        newProfileViewMessage.buildAsync().thenAccept(builtMsg -> {
            builtMsg.editFrom(event.getHook());
            event.reply(reply).setEphemeral(true).queue();
        }).exceptionally(e -> ExceptionHandler.fail(e, event));
    }
}
