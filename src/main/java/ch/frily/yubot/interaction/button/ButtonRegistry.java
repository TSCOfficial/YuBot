package ch.frily.yubot.interaction.button;

import ch.frily.yubot.exception.PermissionDeniedException;
import ch.frily.yubot.interaction.ArgumentComponent;
import ch.frily.yubot.util.Util;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import net.dv8tion.jda.api.entities.IMentionable;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
public class ButtonRegistry {

    /**
     * The package name where the button resources are located.<br>
     * ⚠️ Not using this as a package name will result in the buttons not being registered and therefore unavailable to use!
     * @since v2.6.0
     */
    public static final String REGISTRY_PACKAGE_LOCATION = "button";

    private static ButtonRegistry instance;

    // id/url, Button
    public final Map<String, Button> buttons = new HashMap<>();

    public static ButtonRegistry getInstance(){
        if (instance == null) {
            instance = new ButtonRegistry();
        }
        return instance;
    }

    public void register(List<Button> buttons) {
        buttons.forEach(button -> {
            String idOrUrl = button.getId();
            if (button.getStyle() == ButtonStyle.LINK && !button.getUrl().isBlank()) {
                idOrUrl = button.getUrl();
            }
            this.buttons.put(idOrUrl, button);

            log.info("Registered button '{}'", button.getClass().getSimpleName());
        });
    }

    public void dispatchButtonInteraction(ButtonInteractionEvent event) throws SQLException, IllegalStateException {
        String idOrUrl = ArgumentComponent.extractId(Objects.requireNonNull(event.getButton().getCustomId()));
        if (event.getButton().getStyle() == ButtonStyle.LINK && event.getButton().getUrl() != null) {
            idOrUrl = event.getButton().getUrl();
        }
        Button button = buttons.get(idOrUrl);
        if (button == null) {
            throw new IllegalStateException(String.format("Der Button '%s' konnte nicht gefunden werden.", idOrUrl));
        }

        // Check if user is allowed to execute command, aslong as its on the guild. if its via DM, the message was already verified for permissions
        if (event.getChannelType().isGuild()) {
            if (!Util.isAdministrator(Objects.requireNonNull(event.getMember())) && !button.getAllowedRoles().isEmpty() && button.getAllowedRoles().stream().noneMatch(role -> event.getMember().getRoles().contains(role))) {
                throw new PermissionDeniedException(String.format("Nur Mitglieder\\*innen mit einer der folgenden Rollen können diesen Button verwenden: %s", String.join(", ", button.getAllowedRoles().stream().map(IMentionable::getAsMention).toList())));
            }
        }


        button.execute(event);
    }
}
