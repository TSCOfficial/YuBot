package ch.frily.yubot.service.profile.message;

import ch.frily.yubot.interaction.select.ISelect;
import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.service.profile.Profile;
import ch.frily.yubot.service.profile.select.ProfileUseSelect;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;

import java.util.ArrayList;
import java.util.List;

public class ProfileListMessage extends DynamicMessage {

    public ProfileListMessage(List<Profile> profiles) {
        useComponentsV2();
        List<ContainerChildComponent> children = new ArrayList<>();
        children.add(TextDisplay.ofFormat("# Deine Profile (%d)", profiles.size()));

        if (profiles.isEmpty()) {
            children.add(TextDisplay.of("Keine Profile gefunden."));
            return;
        }

        List<String> preparedProfileStrings = profiles.stream().map((profile) -> {
            String proxy = !profile.proxy().isBlank() ? "(`" + profile.proxy() + "`)" : "";
            return String.format("1. %s %s", profile.name(), proxy);
        }).toList();

        String listedProfiles = String.join("\n", preparedProfileStrings);
        children.add(TextDisplay.of(listedProfiles));

        if (!profiles.isEmpty()) {
            children.add(Separator.createDivider(Separator.Spacing.SMALL));
            ProfileUseSelect profileUseSelect = new ProfileUseSelect();
            profileUseSelect.setMember(profiles.getFirst().parentAccount());

            addComponent(
                    ActionRow.of(
                            profileUseSelect.build()
                    )
            );

            if (profiles.size() >= ISelect.MAX_SELECT_OPTIONS - 1) { // -1 because of the default profile in the selection
                children.add(TextDisplay.ofFormat("-# Es können nur 25 Optionen angezeigt werden. Verwende </profile show:1542519831729934447> um ein spezifisches Profil anzusehen."));
            }
        }

        addComponent(Container.of(children));
    }
}
