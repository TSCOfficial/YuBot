package ch.frily.yubot.service.activemod.message;

import ch.frily.yubot.EnvKey;
import ch.frily.yubot.service.activemod.ActiveMod;
import ch.frily.yubot.service.activemod.ActiveModStatisticChart;
import ch.frily.yubot.service.activemod.ActiveModTracking;
import ch.frily.yubot.service.activemod.button.ActiveModOptInBtn;
import ch.frily.yubot.service.activemod.button.ActiveModOptOutBtn;
import ch.frily.yubot.service.activemod.button.ActiveModShowStatisticBtn;
import ch.frily.yubot.service.activemod.repository.ActiveModControlRepository;
import ch.frily.yubot.service.activemod.repository.ActiveModRepository;
import ch.frily.yubot.service.activemod.repository.ActiveModTrackingRepository;
import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.service.postoffice.ReactiveMessageList;
import ch.frily.yubot.util.Util;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;
import net.dv8tion.jda.api.components.mediagallery.MediaGallery;
import net.dv8tion.jda.api.components.mediagallery.MediaGalleryItem;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class ActiveModDashboardMessage extends DynamicMessage {
    
    public ActiveModDashboardMessage() {
        super();
        useComponentsV2();
        setAllowedMentions();
        setReactiveMessage(ReactiveMessageList.ACTIVE_MOD_DASHBOARD);

        List<ContainerChildComponent> children = new ArrayList<>();
        children.add(TextDisplay.of("# Active Moderation"));
        children.add(TextDisplay.of("Siehe den aktuellen Status der Aktiven Moderator*innen und kontrolliere dein ActiveMod Status."));

        Role activeModRole = EnvKey.ROLE_ACTIVEMOD.getAsRole();
        List<Member> activeMods = Util.getUsersByRole(activeModRole);
        children.add(TextDisplay.ofFormat("## Aktive Moderator*innen (%d)", activeMods.size()));
        if (!activeMods.isEmpty()) {
            children.add(TextDisplay.ofFormat("%s\n%s", activeModRole.getAsMention(), activeMods.stream().map(this::getActiveModDetails).collect(Collectors.joining("\n"))));
        } else {
            children.add(TextDisplay.ofFormat("%s\n*Keine aktiven Moderator\\*innen*", activeModRole.getAsMention()));
        }

        boolean isOptInDisabled = true;
        try {
            isOptInDisabled = !ActiveModControlRepository.isOptInAllowed();
            if (isOptInDisabled) {
                children.add(TextDisplay.of("⚠️ Die Opt-in-Funktion ist temporär deaktiviert."));
            }
        } catch (SQLException _) { }

        // Add statistic
        try {
            Map<Member, List<ActiveModTracking>> activeModTrackingMap = ActiveModTrackingRepository.getActiveModTrackingsAsMap();
            activeModTrackingMap = ActiveModTrackingRepository.completeWithMissingModerators(activeModTrackingMap);
            children.add(MediaGallery.of(
                    MediaGalleryItem.fromFile(new ActiveModStatisticChart().generateChart(activeModTrackingMap))
            ));
        } catch (SQLException _) {
            children.add(TextDisplay.of("⚠️ Der Graph konnte nicht erstellt werden."));
        }


        children.add(Separator.createDivider(Separator.Spacing.LARGE));
        children.add(TextDisplay.of("-# Drückst du während deines Opt-in's auf Opt-in, wird der 30min Timer zurückgesetzt."));
        children.add(
                ActionRow.of(
                        isOptInDisabled ? new ActiveModOptInBtn().build().asDisabled() : new ActiveModOptInBtn().build(),
                        new ActiveModOptOutBtn().build(),
                        new ActiveModShowStatisticBtn().build()
                )
        );

        setComponents(List.of(Container.of(children)));
    }

    private String getActiveModDetails(Member member) {
        try {
            ActiveMod activemod = ActiveModRepository.getModerator(member);
            if (Objects.isNull(activemod)) {
                return member.getEffectiveName();
            }
            String requestNotice = "";
            if (Objects.nonNull(activemod.activityRequestedAt())) {
                requestNotice = " ⏰";
            }
            return "%s (<t:%s:R>)%s".formatted(member.getEffectiveName(), Util.toEpochSeconds(activemod.lastActivityAt()), requestNotice);
        } catch (SQLException _) {
            return member.getEffectiveName();
        }

    }
}
