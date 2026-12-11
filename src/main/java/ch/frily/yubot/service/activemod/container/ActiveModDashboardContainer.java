package ch.frily.yubot.service.activemod.container;

import ch.frily.yubot.container.Container;
import ch.frily.yubot.container.ContainerContext;
import ch.frily.yubot.service.activemod.ActiveMod;
import ch.frily.yubot.service.activemod.repository.ActiveModControlRepository;
import ch.frily.yubot.exception.ExceptionHandler;
import ch.frily.yubot.service.activemod.ActiveModStatisticChart;
import ch.frily.yubot.service.activemod.ActiveModTracking;
import ch.frily.yubot.service.activemod.repository.ActiveModRepository;
import ch.frily.yubot.service.activemod.repository.ActiveModTrackingRepository;
import ch.frily.yubot.service.activemod.button.ActiveModOptInBtn;
import ch.frily.yubot.service.activemod.button.ActiveModOptOutBtn;
import ch.frily.yubot.service.activemod.button.ActiveModShowStatisticBtn;
import ch.frily.yubot.EnvKey;
import ch.frily.yubot.util.Util;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.mediagallery.MediaGallery;
import net.dv8tion.jda.api.components.mediagallery.MediaGalleryItem;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class ActiveModDashboardContainer extends Container {

    public ActiveModDashboardContainer(ContainerContext context) {
        try {
            addTextDisplay("# Active Moderation");
            addTextDisplay("Siehe den aktuellen Status der Aktiven Moderator*innen und kontrolliere dein ActiveMod Status.");

            Role activeModRole = EnvKey.ROLE_ACTIVEMOD.getAsRole();
            List<Member> activeMods = Util.getUsersByRole(activeModRole);
            addFormatedText("## Aktive Moderator*innen (%d)", activeMods.size());
            if (!activeMods.isEmpty()) {
                addFormatedText("%s\n%s", activeModRole.getAsMention(), activeMods.stream().map(this::getActiveModDetails).collect(Collectors.joining("\n")));
            } else {
                addFormatedText("%s\n*Keine aktiven Moderator\\*innen*", activeModRole.getAsMention());
            }

            boolean isOptInDisabled = !ActiveModControlRepository.isOptInAllowed();
            if (isOptInDisabled) {
                addTextDisplay("⚠️ Die Opt-in-Funktion ist temporär deaktiviert.");
            }

            // Add statistic
            Map<Member, List<ActiveModTracking>> activeModTrackingMap = ActiveModTrackingRepository.getActiveModTrackingsAsMap();
            activeModTrackingMap = ActiveModTrackingRepository.completeWithMissingModerators(activeModTrackingMap);
            this.addComponent(MediaGallery.of(
                    MediaGalleryItem.fromFile(new ActiveModStatisticChart().generateChart(activeModTrackingMap))
            ));


            addLineSeparator(Separator.Spacing.LARGE);
            addTextDisplay("-# Drückst du während deines Opt-in's auf Opt-in, wird der 30min Timer zurückgesetzt.");
            this.addComponent(
                    ActionRow.of(
                            isOptInDisabled ? new ActiveModOptInBtn().build().asDisabled() : new ActiveModOptInBtn().build(),
                            new ActiveModOptOutBtn().build(),
                            new ActiveModShowStatisticBtn().build()
                    )
            );
        } catch (Exception e) {
            ExceptionHandler.handle(e);
        }

    }

    private String getActiveModDetails(Member member) {
        try {
            ActiveMod activemod = ActiveModRepository.getModerator(member);
            String requestNotice = "";
            if (Objects.nonNull(activemod.activityRequestedAt())) {
                requestNotice = String.format(" ⏰");
            }
            return "%s (<t:%s:R>)%s".formatted(member.getEffectiveName(), Util.toEpochSeconds(activemod.lastActivityAt()), requestNotice);
        } catch (SQLException _) {
            return member.getEffectiveName();
        }

    }
}
