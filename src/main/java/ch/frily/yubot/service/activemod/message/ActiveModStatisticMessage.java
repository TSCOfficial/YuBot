package ch.frily.yubot.service.activemod.message;

import ch.frily.yubot.service.activemod.ActiveModStatisticChart;
import ch.frily.yubot.service.activemod.ActiveModTracking;
import ch.frily.yubot.service.activemod.select.ActiveModTrackingDetailSelect;
import ch.frily.yubot.service.postoffice.DynamicMessage;
import ch.frily.yubot.util.Util;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;
import net.dv8tion.jda.api.components.mediagallery.MediaGallery;
import net.dv8tion.jda.api.components.mediagallery.MediaGalleryItem;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.entities.Member;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ActiveModStatisticMessage extends DynamicMessage {

    private final Member initiator;

    public ActiveModStatisticMessage(Map<Member, List<ActiveModTracking>> activeModTrackingMap, Member initiator) {
        this.initiator = initiator;
        useComponentsV2();
        setAllowedMentions();

        List<ContainerChildComponent> children = new ArrayList<>();
        children.add(TextDisplay.of("## Statistik der aktiven Moderatoren"));

        activeModTrackingMap.forEach((member, trackings) -> {
            children.add(createModSection(member, trackings));
        });

        if (activeModTrackingMap.isEmpty()) {
            children.add(TextDisplay.of("Es sind keine aktiven Moderatoren vorhanden."));
        }

        ActiveModTrackingDetailSelect detailSelect = new ActiveModTrackingDetailSelect();
        detailSelect.setActiveModTrackingMap(activeModTrackingMap);

        children.add(MediaGallery.of(
                MediaGalleryItem.fromFile(new ActiveModStatisticChart().generateChart(activeModTrackingMap))
        ));

        children.add(Separator.createDivider(Separator.Spacing.LARGE));

        children.add(
                ActionRow.of(
                        detailSelect.build()
                )
        );
        addComponent(Container.of(children));
    }

    public ContainerChildComponent createModSection(Member member, List<ActiveModTracking> trackings){
        int totalActiveMinutes = trackings.stream().map(ActiveModTracking::activeTime).reduce(0, Integer::sum);
        ActiveModTracking currentMonthTracking = trackings.stream().filter(tracking -> Objects.equals(tracking.month(), YearMonth.now())).findFirst().orElse(null);
        YearMonth lastMonth = YearMonth.now().minusMonths(1);
        ActiveModTracking lastMonthTracking = trackings.stream().filter(tracking -> Objects.equals(tracking.month(), lastMonth)).findFirst().orElse(null);

        String thisMonth = "Diesen Monat: *Nicht registriert*";
        if (currentMonthTracking != null) {
            thisMonth = String.format("Diesen Monat: %s", Util.calcDuration(currentMonthTracking.activeTime()));
        }

        StringBuilder tendencySB = new StringBuilder();
        if (currentMonthTracking != null && lastMonthTracking != null) {
            tendencySB.append("(");
            tendencySB.append(calculateTendency(currentMonthTracking.activeTime(), lastMonthTracking.activeTime(),
                    currentMonthTracking.month(), LocalDate.now()));
            tendencySB.append(")");
        }

        String youTag = member == initiator ? "*(Du)*" : "";

        String activeTag = Util.isActiveMod(member) ? "<:active1:1527044015927721984><:active2:1527044016942616748><:active3:1527044018276536403>" : "";

        return TextDisplay.ofFormat("""
                        ### [%s](https://discord.com/users/%s) %s %s
                        Total: %s
                        %s %s
                        -# ** **
                        """,
                member.getEffectiveName(), member.getId(), activeTag, youTag,
                Util.calcDuration(totalActiveMinutes),
                thisMonth, tendencySB
        );
    }

    static String calculateTendency(int currentMonthMinutes, int lastMonthMinutes, YearMonth currentMonth, LocalDate today) {
        if (lastMonthMinutes == 0) {
            return "📈 Neu";
        }

        int currentMonthDays = currentMonth.equals(YearMonth.from(today))
                ? today.getDayOfMonth()
                : currentMonth.lengthOfMonth();
        int lastMonthDays = currentMonth.minusMonths(1).lengthOfMonth();
        double relativeChange = ((double) currentMonthMinutes / currentMonthDays)
                / ((double) lastMonthMinutes / lastMonthDays) - 1;
        long percentage = Math.round(relativeChange * 100);

        if (percentage > 0) {
            return String.format("📈 +%d%%", percentage);
        }
        if (percentage < 0) {
            return String.format("📉 %d%%", percentage);
        }
        return "➡️ 0%";
    }
}
